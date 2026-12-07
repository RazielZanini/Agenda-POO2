package agenda.commands;

import agenda.models.Compromisso;
import agenda.models.CompromissoDAO;

import java.util.logging.Logger;

public class ExcluirCommand implements Command {
    private static final Logger LOG = Logger.getLogger(ExcluirCommand.class.getName());
    private final CompromissoDAO dao;
    private final Compromisso compromisso;

    public ExcluirCommand(CompromissoDAO dao, Compromisso compromisso) {
        this.dao = dao;
        this.compromisso = compromisso;
    }

    @Override
    public void execute() throws Exception {
        LOG.fine("Executando comando Excluir");
        dao.excluir(compromisso.codigo);
        LOG.fine("Comando Excluir finalizado");
    }
}
