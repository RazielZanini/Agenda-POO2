package agenda.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Compromisso {
    public int codigo;
    public String descricao;
    public LocalDate data;
    public LocalTime horario;
    public String contato;
    public String telefone;
    public String situacao; // "Pendente" ou "Concluído"

    public boolean estaAtrasado() {
        return situacao.equals("Pendente")
                && LocalDateTime.of(data, horario).isBefore(LocalDateTime.now());
    }
}
