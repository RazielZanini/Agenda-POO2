package agenda;

import agenda.UI.TelaPrincipal;
import agenda.utils.MyFormatter;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

public class Main {
    // Logger "pai": todas as classes do pacote agenda herdam esta configuração.
    // Fica em um atributo para não ser descartado pelo coletor de lixo.
    private static final Logger LOG = Logger.getLogger("agenda");

    public static void main(String[] args) throws IOException {
        FileHandler arquivo = new FileHandler("agenda.log", true); // true = não apaga o anterior
        arquivo.setEncoding("UTF-8");
        arquivo.setLevel(Level.ALL);
        arquivo.setFormatter(new MyFormatter());
        LOG.addHandler(arquivo);
        LOG.setLevel(Level.ALL);

        LOG.fine("Aplicação iniciada");
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
