package com.fixon.projeto;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "spring.profiles.active=dev")
class FluxosPrincipaisIntegrationTests {

    private static final Pattern ID_PATTERN = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");

    @LocalServerPort
    private int port;

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void loginFuncionaParaTodosOsPerfisDeTeste() throws Exception {
        assertLogin("admin@bat.com", "ADMIN", "/adm/dashboard");
        assertLogin("operador@bat.com", "OPERADOR", "/operador/dashboard");
        assertLogin("tecnico@bat.com", "TECNICO", "/tecnico/dashboard");
    }

    @Test
    void fluxoPrincipalDeChamadoFuncionaAteFinalizar() throws Exception {
        HttpResponse<String> maquinas = get("/api/maquinas");
        assertOk(maquinas);
        assertThat(maquinas.body()).contains("MAQ-001", "MAQ-002", "MAQ-003");

        String novoChamado = """
                {
                  "operadorId": 1,
                  "setor": "Producao",
                  "maquina": "MAQ-001",
                  "categoria": "Mecanica",
                  "prioridade": "ALTA",
                  "descricao": "Equipamento parou durante operacao de teste automatizado.",
                  "imagem": ""
                }
                """;

        HttpResponse<String> criado = postJson("/api/chamados", novoChamado);
        assertOk(criado);
        assertThat(criado.body()).contains("\"status\":\"ABERTO\"");
        long chamadoId = extractId(criado.body());

        HttpResponse<String> disponiveis = get("/api/chamados/disponiveis");
        assertOk(disponiveis);
        assertThat(disponiveis.body()).contains("\"status\":\"ABERTO\"");

        assertStatus(postJson("/api/chamados/" + chamadoId + "/assumir?tecnicoId=1", ""), "ASSUMIDO");
        assertStatus(postJson("/api/chamados/" + chamadoId + "/deslocamento", ""), "DESLOCAMENTO");
        assertStatus(postJson("/api/chamados/" + chamadoId + "/chegada", ""), "NO_LOCAL");
        assertStatus(postJson("/api/chamados/" + chamadoId + "/atendimento", ""), "ATENDIMENTO");
        assertStatus(postJson("/api/chamados/" + chamadoId + "/finalizar", ""), "FINALIZADO");
    }

    @Test
    void paginasEAssetsPrincipaisRespondem() throws Exception {
        String[] paginas = {
                "/", "/login",
                "/adm/dashboard", "/adm/chamados", "/adm/maquinas", "/adm/usuarios", "/adm/perfil", "/adm/configuracoes",
                "/operador/dashboard", "/operador/novo-chamado", "/operador/meus-chamados", "/operador/historico",
                "/operador/perfil", "/operador/configuracoes",
                "/tecnico/dashboard", "/tecnico/chamados-disponiveis", "/tecnico/historico", "/tecnico/perfil",
                "/tecnico/configuracoes"
        };

        for (String pagina : paginas) {
            HttpResponse<String> response = get(pagina);
            assertOk(response);
            assertThat(response.body()).contains("<html");
        }

        String[] assets = {
                "/css/login.css", "/css/dashbord.ADM.css", "/css/chamador.adm.css", "/css/maquinas.adm.css",
                "/css/usuario.adm.css", "/css/perfil.adm.css", "/css/configuracao.adm.css", "/css/operador.css",
                "/css/op.Novo-chamado.css", "/css/op.meus-chamados.css", "/css/op.historico.css",
                "/css/op.meu-perfil.css", "/css/op.config.css", "/css/dashbord.tce.css",
                "/css/tec.Chdisponivel.css", "/css/tec.historico.css", "/css/tec.perfil.css", "/css/tec.config.css",
                "/js/login.js", "/js/bat-settings.js", "/js/dashbord.adm.js", "/js/chamados.adm.js",
                "/js/maquinas.adm.js", "/js/usuario.adm.js", "/js/perfil.adm.js", "/js/configuracao.adm.js",
                "/js/op-settings.js", "/js/operador.js", "/js/op.Novo-chamado.js", "/js/op.meus-chmados.js",
                "/js/op.historico.js", "/js/op.meu-perfil.js", "/js/op.config.js", "/js/dashbord.tec.js",
                "/js/tec.Chdisponivel.js", "/js/tec.historicoAtend.js", "/js/tec.perfil.js", "/js/tc.config.js"
        };

        for (String asset : assets) {
            HttpResponse<String> response = get(asset);
            assertOk(response);
            assertThat(response.body()).isNotBlank();
        }
    }

    private void assertLogin(String email, String perfil, String redirectUrl) throws Exception {
        String body = """
                {
                  "email": "%s",
                  "senha": "senha123"
                }
                """.formatted(email);

        HttpResponse<String> response = postJson("/api/auth/login", body);
        assertOk(response);
        assertThat(response.body()).contains("\"perfil\":\"" + perfil + "\"");
        assertThat(response.body()).contains("\"redirectUrl\":\"" + redirectUrl + "\"");
    }

    private void assertStatus(HttpResponse<String> response, String status) {
        assertOk(response);
        assertThat(response.body()).contains("\"status\":\"" + status + "\"");
    }

    private void assertOk(HttpResponse<String> response) {
        assertThat(response.statusCode()).isBetween(200, 299);
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(path)).GET().build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postJson(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : body))
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private long extractId(String json) {
        Matcher matcher = ID_PATTERN.matcher(json);
        assertThat(matcher.find()).isTrue();
        return Long.parseLong(matcher.group(1));
    }
}
