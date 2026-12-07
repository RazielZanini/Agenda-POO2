package agenda.commands;

import agenda.models.Compromisso;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

public class LembreteWhatsAppCommand implements Command {
    private static final Logger LOG = Logger.getLogger(LembreteWhatsAppCommand.class.getName());
    private final Compromisso compromisso;

    public LembreteWhatsAppCommand(Compromisso compromisso) {
        this.compromisso = compromisso;
    }

    @Override
    public void execute() throws Exception {
        LOG.fine("Preparando lembrete do compromisso " + compromisso.codigo);
        String mensagem = "Olá, " + compromisso.contato + "! Lembrete: " + compromisso.descricao
                + " no dia " + compromisso.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + " às " + compromisso.horario.format(DateTimeFormatter.ofPattern("HH:mm")) + ".";
        LOG.finer("Mensagem: " + mensagem);

        String texto = URLEncoder.encode(mensagem, StandardCharsets.UTF_8).replace("+", "%20");
        String url = "https://wa.me/" + compromisso.telefone + "?text=" + texto;
        LOG.finest("URL gerada: " + url);

        Desktop.getDesktop().browse(new URI(url));
        LOG.fine("Navegador aberto; o envio é confirmado pelo usuário");
    }
}
