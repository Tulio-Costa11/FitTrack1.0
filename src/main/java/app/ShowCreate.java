package app;

import config.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * Utilitário para exibir no console o equivalente a "SHOW CREATE TABLE"
 * (estilo MySQL) para o PostgreSQL atualmente conectado.
 *
 * Observação: O PostgreSQL não possui um comando nativo "SHOW CREATE TABLE".
 * Aqui nós reconstruímos um DDL aproximado usando information_schema e pg_catalog
 * cobrindo colunas, tipos, nulabilidade, default, PK e FKs.
 */
public final class ShowCreate {

    private ShowCreate() {}

    public static void printCurrentSchema() {
        try (Connection conn = ConnectionFactory.getConnection()) {
            List<String> tables = listPublicTables(conn);

            if (tables.isEmpty()) {
                System.out.println("[ShowCreate] Nenhuma tabela encontrada no schema public.");
                return;
            }

            System.out.println("\n================= SCHEMA ATUAL (DDL aproximado) =================\n");
            for (String table : tables) {
                try {
                    String ddl = buildCreateTable(conn, table);
                    System.out.println(ddl);
                    System.out.println();
                } catch (SQLException e) {
                    System.out.printf("[ShowCreate] Falha ao gerar DDL da tabela %s: %s%n", table, e.getMessage());
                }
            }
            System.out.println("================================================================\n");
        } catch (SQLException e) {
            System.out.println("[ShowCreate] Erro ao abrir conexão: " + e.getMessage());
        }
    }

    private static List<String> listPublicTables(Connection conn) throws SQLException {
        String sql = "SELECT table_name " +
                "FROM information_schema.tables " +
                "WHERE table_schema = 'public' AND table_type = 'BASE TABLE' " +
                "ORDER BY table_name";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> list = new ArrayList<>();
            while (rs.next()) {
                list.add(rs.getString("table_name"));
            }
            return list;
        }
    }

    private static String buildCreateTable(Connection conn, String table) throws SQLException {
        List<ColumnDef> columns = loadColumns(conn, table);
        List<String> pk = loadPrimaryKey(conn, table);
        List<ForeignKey> fks = loadForeignKeys(conn, table);

        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE public.").append(quoteIdent(table)).append(" (\n");

        List<String> parts = new ArrayList<>();
        for (ColumnDef c : columns) {
            StringBuilder col = new StringBuilder("    ");
            col.append(quoteIdent(c.name)).append(" ").append(renderType(c));
            if (!c.nullable) col.append(" NOT NULL");
            if (c.defaultExpr != null && !c.defaultExpr.isBlank()) {
                col.append(" DEFAULT ").append(c.defaultExpr);
            }
            parts.add(col.toString());
        }

        if (!pk.isEmpty()) {
            parts.add("    CONSTRAINT " + quoteIdent(table + "_pkey") +
                    " PRIMARY KEY (" + joinQuoted(pk) + ")");
        }

        // Agrupar FKs por constraint para suportar multi-coluna
        Map<String, List<ForeignKey>> byName = new LinkedHashMap<>();
        for (ForeignKey fk : fks) {
            byName.computeIfAbsent(fk.name, k -> new ArrayList<>()).add(fk);
        }
        for (Map.Entry<String, List<ForeignKey>> entry : byName.entrySet()) {
            List<ForeignKey> group = entry.getValue();
            group.sort(Comparator.comparingInt(f -> f.ordinal));
            String constraintName = entry.getKey();

            List<String> cols = new ArrayList<>();
            List<String> refCols = new ArrayList<>();
            String refTable = null;
            for (ForeignKey fk : group) {
                cols.add(fk.column);
                refCols.add(fk.refColumn);
                refTable = fk.refTable; // todas iguais no grupo
            }
            String fkPart = String.format(
                    "    CONSTRAINT %s FOREIGN KEY (%s) REFERENCES %s (%s)",
                    quoteIdent(constraintName),
                    joinQuoted(cols),
                    "public." + quoteIdent(refTable),
                    joinQuoted(refCols)
            );
            parts.add(fkPart);
        }

        sb.append(String.join(",\n", parts));
        sb.append("\n);");
        return sb.toString();
    }

    private static List<ColumnDef> loadColumns(Connection conn, String table) throws SQLException {
        String sql = "SELECT column_name, data_type, is_nullable, column_default, " +
                "character_maximum_length, numeric_precision, numeric_scale " +
                "FROM information_schema.columns " +
                "WHERE table_schema='public' AND table_name=? " +
                "ORDER BY ordinal_position";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) {
                List<ColumnDef> list = new ArrayList<>();
                while (rs.next()) {
                    ColumnDef c = new ColumnDef();
                    c.name = rs.getString("column_name");
                    c.dataType = rs.getString("data_type");
                    c.nullable = "YES".equalsIgnoreCase(rs.getString("is_nullable"));
                    c.defaultExpr = rs.getString("column_default");
                    c.charLen = rs.getObject("character_maximum_length") != null ? rs.getInt("character_maximum_length") : null;
                    c.precision = rs.getObject("numeric_precision") != null ? rs.getInt("numeric_precision") : null;
                    c.scale = rs.getObject("numeric_scale") != null ? rs.getInt("numeric_scale") : null;
                    list.add(c);
                }
                return list;
            }
        }
    }

    private static List<String> loadPrimaryKey(Connection conn, String table) throws SQLException {
        String sql = "SELECT kcu.column_name, kcu.ordinal_position " +
                "FROM information_schema.table_constraints tc " +
                "JOIN information_schema.key_column_usage kcu ON tc.constraint_name = kcu.constraint_name " +
                "AND tc.table_schema = kcu.table_schema " +
                "WHERE tc.table_schema='public' AND tc.table_name=? AND tc.constraint_type='PRIMARY KEY' " +
                "ORDER BY kcu.ordinal_position";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> cols = new ArrayList<>();
                while (rs.next()) cols.add(rs.getString("column_name"));
                return cols;
            }
        }
    }

    private static List<ForeignKey> loadForeignKeys(Connection conn, String table) throws SQLException {
        String sql = "SELECT tc.constraint_name, kcu.column_name, ccu.table_name AS foreign_table_name, " +
                "ccu.column_name AS foreign_column_name, kcu.ordinal_position " +
                "FROM information_schema.table_constraints tc " +
                "JOIN information_schema.key_column_usage kcu ON tc.constraint_name = kcu.constraint_name " +
                "AND tc.table_schema = kcu.table_schema " +
                "JOIN information_schema.referential_constraints rc ON tc.constraint_name = rc.constraint_name " +
                "AND tc.table_schema = rc.constraint_schema " +
                "JOIN information_schema.constraint_column_usage ccu ON rc.unique_constraint_name = ccu.constraint_name " +
                "AND rc.unique_constraint_schema = ccu.constraint_schema " +
                "WHERE tc.constraint_type = 'FOREIGN KEY' AND tc.table_schema = 'public' AND tc.table_name = ? " +
                "ORDER BY tc.constraint_name, kcu.ordinal_position";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) {
                List<ForeignKey> list = new ArrayList<>();
                while (rs.next()) {
                    ForeignKey fk = new ForeignKey();
                    fk.name = rs.getString("constraint_name");
                    fk.column = rs.getString("column_name");
                    fk.refTable = rs.getString("foreign_table_name");
                    fk.refColumn = rs.getString("foreign_column_name");
                    fk.ordinal = rs.getInt("ordinal_position");
                    list.add(fk);
                }
                return list;
            }
        }
    }

    private static String renderType(ColumnDef c) {
        String t = c.dataType;
        // Ajustes comuns para tipos com comprimento/precisão
        return switch (t) {
            case "character varying", "varchar" ->
                c.charLen != null ? "varchar(" + c.charLen + ")" : "varchar";
            case "character", "char" ->
                c.charLen != null ? "char(" + c.charLen + ")" : "char";
            case "numeric", "decimal" ->
                (c.precision != null && c.scale != null) ? "numeric(" + c.precision + "," + c.scale + ")"
                : (c.precision != null) ? "numeric(" + c.precision + ")"
                : "numeric";
            default -> t; // outros são usados como retornam do information_schema
        };
    }

    private static String quoteIdent(String ident) {
        // Simples aspas duplas com escape de aspas duplas
        return '"' + ident.replace("\"", "\"\"") + '"';
    }

    private static String joinQuoted(List<String> idents) {
        List<String> q = new ArrayList<>();
        for (String s : idents) q.add(quoteIdent(s));
        return String.join(", ", q);
    }

    private static class ColumnDef {
        String name;
        String dataType;
        boolean nullable;
        String defaultExpr;
        Integer charLen;
        Integer precision;
        Integer scale;
    }

    private static class ForeignKey {
        String name;
        String column;
        String refTable;
        String refColumn;
        int ordinal;
    }
}
