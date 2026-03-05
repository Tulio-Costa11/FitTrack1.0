package service;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.ai.openai.models.*;
import com.azure.core.credential.AzureKeyCredential;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import dao.TreinoDAO;
import dao.TreinoExercicioDAO;
import model.Treino;
import model.TreinoExercicio;

import java.sql.SQLException;

import java.util.List;

public class AzureAIService {

    private static final String API_KEY = System.getenv("AZURE_OPENAI_KEY");
    private static final String ENDPOINT = System.getenv().getOrDefault("AZURE_OPENAI_ENDPOINT", "https://fittrack.openai.azure.com/");
    private static final String DEPLOYMENT = System.getenv().getOrDefault("AZURE_OPENAI_DEPLOYMENT", "gpt-4o");

    private final OpenAIClient client;
    private final Gson gson = new Gson();

    public AzureAIService() {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("Variável de ambiente AZURE_OPENAI_KEY não configurada.");
        }

        this.client = new OpenAIClientBuilder()
                .credential(new AzureKeyCredential(API_KEY))
                .endpoint(ENDPOINT)
                .buildClient();
    }

    /**
     * Método antigo – mantém compatibilidade com /ia/perguntar
     */
    public String gerarResposta(String pergunta) {

        ChatCompletionsOptions opts = new ChatCompletionsOptions(
                List.of(
                        new ChatRequestSystemMessage("Você é um treinador especializado em treinos personalizados."),
                        new ChatRequestUserMessage(pergunta)
                )
        );

        ChatCompletions completions = client.getChatCompletions(DEPLOYMENT, opts);

        return completions
                .getChoices()
                .get(0)
                .getMessage()
                .getContent();
    }

    /**
     * NOVO — gera treino + salva no banco
     */
    public Treino gerarTreinoAutomatico(int idUsuario, String pedidoTexto) throws SQLException {

        // PROMPT ESPECÍFICO PARA JSON
        String systemPrompt = """
            Você é um treinador de musculação especialista.
            Gere um treino no formato JSON válido. Sem texto extra.

            Formato EXATO:

            {
              "nome": "Treino de Peito",
              "objetivo": "Hipertrofia no peitoral",
              "exercicios": [
                { "nomeExercicio": "Supino Reto", "series": 4, "repeticoes": 10 },
                { "nomeExercicio": "Crucifixo", "series": 3, "repeticoes": 12 }
              ]
            }

            Regras:
            - Sempre responda SOMENTE o JSON, nada fora dele.
            - "nomeExercicio", "series" e "repeticoes" são obrigatórios.
            - Entre 4 e 8 exercícios.
        """;

        ChatCompletionsOptions opts = new ChatCompletionsOptions(
                List.of(
                        new ChatRequestSystemMessage(systemPrompt),
                        new ChatRequestUserMessage(pedidoTexto)
                )
        );

        ChatCompletions completions = client.getChatCompletions(DEPLOYMENT, opts);

        String conteudo = completions
                .getChoices()
                .get(0)
                .getMessage()
                .getContent();

        // GARANTE QUE PEGAMOS SÓ O JSON
        String jsonLimpo = extrairJson(conteudo);

        // CONVERTE PARA DTO
        PlanoTreinoDTO plano;
        try {
            plano = gson.fromJson(jsonLimpo, PlanoTreinoDTO.class);
        } catch (JsonSyntaxException e) {
            throw new RuntimeException("JSON inválido retornado pela IA: " + conteudo);
        }

        if (plano == null || plano.nome == null) {
            throw new RuntimeException("A IA não retornou um treino válido");
        }

        TreinoDAO treinoDAO = new TreinoDAO();
        TreinoExercicioDAO treinoExercicioDAO = new TreinoExercicioDAO();

        // Criar treino
        Treino treino = new Treino();
        treino.setIdUsuario(idUsuario);
        treino.setNome(plano.nome);
        treino.setObjetivo(plano.objetivo);

        treino = treinoDAO.inserir(treino); // pega idTreino

        // Criar exercícios
        for (ExercicioDTO ex : plano.exercicios) {

            TreinoExercicio te = new TreinoExercicio();
            te.setIdTreino(treino.getIdTreino());
            te.setNomeExercicio(ex.nomeExercicio);
            te.setSeries(ex.series);
            te.setRepeticoes(ex.repeticoes);

            treinoExercicioDAO.inserir(te);
        }

        return treino;
    }

    /**
     * Extrai JSON mesmo se o modelo mandar texto extra
     */
    private String extrairJson(String texto) {
        int inicio = texto.indexOf('{');
        int fim = texto.lastIndexOf('}');
        if (inicio >= 0 && fim > inicio) {
            return texto.substring(inicio, fim + 1);
        }
        return texto;
    }

    // DTOs internos
    private static class PlanoTreinoDTO {
        String nome;
        String objetivo;
        List<ExercicioDTO> exercicios;
    }

    private static class ExercicioDTO {
        String nomeExercicio;
        Integer series;
        Integer repeticoes;
    }
}
