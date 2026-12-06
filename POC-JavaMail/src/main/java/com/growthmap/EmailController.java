package com.growthmap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

import java.util.List;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final EmailService emailService;

    @Value("${app.url:}")
    private String urlSite;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    public record CadastroRequest(String nome, String email, String cargo, List<String> modulos) {}
    public record EventoRequest(String nome, String email, String evento, String area, String data) {}

    private String seguro(String valor) {
        return HtmlUtils.htmlEscape(valor == null ? "" : valor);
    }

    private String formatarData(String data) {
        if (data != null && data.matches("\\d{4}-\\d{2}-\\d{2}.*")) {
            return data.substring(8, 10) + "/" + data.substring(5, 7) + "/" + data.substring(0, 4);
        }
        return data;
    }

    private String descricaoModulo(String modulo, String cargo) {
        boolean professor = cargo != null && cargo.toLowerCase().contains("professor");
        return switch (modulo) {
            case "Painel de Eventos" -> "organize tarefas, provas e atividades no calendário.";
            case "Filiais" -> "acompanhe as unidades e descubra onde vale mais a pena investir.";
            case "Gráficos / Dashboard" -> professor
                    ? "acompanhe a sua dashboard pedagógica, com o desempenho do ENEM na região da sua filial e nas áreas que você leciona."
                    : "veja o desempenho do ENEM por região e por área do conhecimento.";
            case "Gerenciamento de Usuários" -> "cadastre e acompanhe os professores e coordenadores da empresa.";
            case "Notificações" -> "escolha quais avisos por e-mail a sua equipe recebe.";
            default -> "disponível para o seu perfil.";
        };
    }

    private String apresentacaoCargo(String cargo) {
        if (cargo == null || cargo.isBlank()) {
            return "o seu acesso já está liberado.";
        }
        String c = cargo.toLowerCase();
        if (c.contains("diretor")) {
            return "você entrou como <strong>" + seguro(cargo) + "</strong>, com acesso completo: além de acompanhar "
                    + "os resultados, você administra usuários, filiais e as configurações do sistema.";
        }
        if (c.contains("coordenador")) {
            return "você entrou como <strong>" + seguro(cargo) + "</strong>, para acompanhar as unidades, organizar "
                    + "a agenda da equipe e usar os gráficos de desempenho nas decisões pedagógicas.";
        }
        if (c.contains("professor")) {
            return "você entrou como <strong>" + seguro(cargo) + "</strong>, para acompanhar seus eventos e "
                    + "a sua dashboard pedagógica, com os dados da filial em que você atua.";
        }
        return "você entrou como <strong>" + seguro(cargo) + "</strong>.";
    }

    private String listaPorOnde(List<String> modulos, String cargo) {
        List<String> lista = (modulos == null || modulos.isEmpty())
                ? List.of("Painel de Eventos", "Gráficos / Dashboard")
                : modulos;
        StringBuilder itens = new StringBuilder();
        int numero = 1;
        for (String modulo : lista) {
            itens.append("<strong>").append(numero++).append(". ").append(seguro(modulo)).append(":</strong> ")
                    .append(descricaoModulo(modulo, cargo)).append("<br>");
        }
        return "<div style=\"margin:8px 0 22px 0;padding:18px 22px;background:#f4eff1;border-left:5px solid #7a1f3d;border-radius:8px\">"
                + "<div style=\"font-size:16px;font-weight:bold;color:#7a1f3d;margin-bottom:10px\">O que você pode acessar</div>"
                + "<div style=\"font-size:16px;line-height:1.8;color:#2b2b2b\">" + itens + "</div></div>";
    }

    private String paragrafo(String texto) {
        return "<p style=\"margin:0 0 18px 0;font-size:17px;line-height:1.7;color:#2b2b2b\">" + texto + "</p>";
    }

    private String botao(String texto, String caminho) {
        if (urlSite == null || urlSite.isBlank()) {
            return "";
        }
        String base = urlSite.replaceAll("/+$", "");
        return "<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin:28px 0 8px 0\"><tr>"
                + "<td bgcolor=\"#7a1f3d\" style=\"border-radius:30px\">"
                + "<a href=\"" + seguro(base + caminho) + "\" style=\"display:inline-block;padding:16px 40px;"
                + "font-size:15px;font-weight:bold;letter-spacing:0.5px;color:#ffffff;text-decoration:none\">"
                + texto + "</a></td></tr></table>";
    }

    private String montarEmail(String chamada, String titulo, String corpo) {
        String fonte = "font-family:Geologica,Poppins,Arial,Helvetica,sans-serif;";
        return "<div style=\"background:#e9e9e9;padding:32px 12px;" + fonte + "\">"
                + "<table role=\"presentation\" align=\"center\" width=\"600\" cellpadding=\"0\" cellspacing=\"0\" "
                + "style=\"width:100%;max-width:600px;background:#ffffff;border-radius:18px;overflow:hidden\">"

                // topo navy
                + "<tr><td bgcolor=\"#161658\" style=\"background:#161658;padding:36px 40px 4px 40px;color:#ffffff\">"
                + "<div style=\"font-size:15px;font-weight:bold;letter-spacing:3px;color:#ffffff\">GROWTH MAP</div>"
                + "<div style=\"margin-top:26px;font-size:14px;letter-spacing:1px;color:#d9a7b8\">" + chamada + "</div>"
                + "<div style=\"margin-top:8px;padding-bottom:28px;font-size:34px;line-height:1.25;font-weight:bold;color:#ffffff\">"
                + titulo + "</div>"
                + "</td></tr>"

                // diagonal (navy mais baixo à esquerda, igual à home)
                + "<tr><td bgcolor=\"#ffffff\" style=\"font-size:0;line-height:0;padding:0;background:#ffffff\">"
                + "<div style=\"width:0;height:0;margin-top:-1px;border-top:45px solid #161658;border-right:600px solid #ffffff;\"></div>"
                + "</td></tr>"

                // conteúdo
                + "<tr><td style=\"padding:20px 40px 36px 40px;" + fonte + "\">" + corpo + "</td></tr>"

                // rodapé
                + "<tr><td bgcolor=\"#7a1f3d\" style=\"background:#7a1f3d;padding:26px 40px;color:#ffffff;" + fonte + "\">"
                + "<div style=\"font-size:15px;font-weight:bold;letter-spacing:2px\">GROWTH MAP</div>"
                + "<div style=\"margin-top:6px;font-size:13px;line-height:1.6;color:#f1d9e1\">"
                + "Transformando dados em aprovação.<br>Dúvidas? Escreva para atendimento@growthmap.com.br</div>"
                + "</td></tr>"
                + "</table></div>";
    }

    @PostMapping("/cadastro")
    public ResponseEntity<String> cadastro(@RequestBody CadastroRequest req) {
        if (req.email() == null || req.email().isBlank()) {
            return ResponseEntity.badRequest().body("email é obrigatório");
        }

        String corpo = paragrafo("Olá, <strong>" + seguro(req.nome()) + "</strong>!")
                + paragrafo("Seu cadastro no Growth Map foi concluído com sucesso e " + apresentacaoCargo(req.cargo())
                + " A partir de agora você pode tomar decisões com base em dados reais, e não apenas em intuição.")
                + listaPorOnde(req.modulos(), req.cargo())
                + paragrafo("Para entrar, use o e-mail e a senha definidos no seu cadastro. "
                + "Se você não reconhece este cadastro, ignore esta mensagem ou fale com o atendimento.")
                + botao("ACESSAR O GROWTH MAP", "/login.html");

        emailService.enviarEmail(req.email(), "Bem-vindo ao Growth Map",
                montarEmail((req.cargo() == null || req.cargo().isBlank()) ? "SEU ACESSO ESTÁ LIBERADO" : "ACESSO DE " + seguro(req.cargo()).toUpperCase(), "Bem-vindo ao Growth Map!", corpo));
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/evento")
    public ResponseEntity<String> evento(@RequestBody EventoRequest req) {
        if (req.email() == null || req.email().isBlank()) {
            return ResponseEntity.badRequest().body("email é obrigatório");
        }

        String linha = "<td style=\"padding:10px 0;border-bottom:1px solid #e3d6db;font-size:15px;color:#7a1f3d;"
                + "font-weight:bold;width:110px\">";
        String valor = "<td style=\"padding:10px 0;border-bottom:1px solid #e3d6db;font-size:17px;color:#2b2b2b\">";

        String linhaArea = (req.area() == null || req.area().isBlank()) ? ""
                : "<tr>" + linha + "Área</td>" + valor + seguro(req.area()) + "</td></tr>";

        String detalhes = "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" "
                + "style=\"margin:8px 0 24px 0;padding:8px 22px;background:#f4eff1;border-left:5px solid #7a1f3d;border-radius:8px\">"
                + "<tr>" + linha + "Evento</td>" + valor + "<strong>" + seguro(req.evento()) + "</strong></td></tr>"
                + linhaArea
                + "<tr>" + linha + "Data</td>" + valor + seguro(formatarData(req.data())) + "</td></tr>"
                + "</table>";

        String corpo = paragrafo("Olá, <strong>" + seguro(req.nome()) + "</strong>!")
                + paragrafo("Um novo evento foi registrado no calendário do Growth Map e ele envolve você. "
                + "Confira abaixo as informações para se organizar com antecedência:")
                + detalhes
                + paragrafo("Você pode ver todos os detalhes no <strong>Painel de Eventos</strong>, onde também é possível "
                + "acompanhar o que já foi feito e marcar o evento como concluído.")
                + botao("ABRIR O PAINEL DE EVENTOS", "/dashboard/painelEventos.html")
                + "<p style=\"margin:24px 0 0 0;font-size:14px;line-height:1.6;color:#777777\">"
                + "Você recebe este aviso porque as notificações de evento estão ativadas para a sua empresa. "
                + "Quem administra o sistema pode alterar isso na página de Notificações.</p>";

        emailService.enviarEmail(req.email(), "Novo evento no Growth Map: " + seguro(req.evento()),
                montarEmail("NOVO EVENTO NO CALENDÁRIO", "Você tem um evento marcado", corpo));
        return ResponseEntity.accepted().build();
    }
}