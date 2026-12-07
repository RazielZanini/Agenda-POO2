package agenda.commands;

import agenda.models.Compromisso;
import agenda.models.CompromissoDAO;

import java.util.logging.Logger;

public class CadastrarCommand implements Command {
    private static final Logger LOG = Logger.getLogger(CadastrarCommand.class.getName());
    private final CompromissoDAO dao;
    private final Compromisso compromisso;

    public CadastrarCommand(CompromissoDAO dao, Compromisso compromisso) {
        this.dao = dao;
        this.compromisso = compromisso;
    }

    @Override
    public void execute() throws Exception {
        LOG.fine("Executando comando Cadastrar");
        dao.inserir(compromisso);
        LOG.fine("Comando Cadastrar finalizado");
    }
}
