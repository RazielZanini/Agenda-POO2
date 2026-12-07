package agenda.commands;

import agenda.models.Compromisso;
import agenda.models.CompromissoDAO;

import java.util.logging.Logger;

public class AlterarCommand implements Command {
    private static final Logger LOG = Logger.getLogger(AlterarCommand.class.getName());
    private final CompromissoDAO dao;
    private final Compromisso compromisso;

    public AlterarCommand(CompromissoDAO dao, Compromisso compromisso) {
        this.dao = dao;
        this.compromisso = compromisso;
    }

    @Override
    public void execute() throws Exception {
        LOG.fine("Executando comando Alterar");
        dao.alterar(compromisso);
        LOG.fine("Comando Alterar finalizado");
    }
}
