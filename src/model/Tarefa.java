package model;

public class Tarefa {
    private long id;
    private String descricao;
    private boolean concluida;

    public Tarefa() {}

    // Construtor completo
    public Tarefa(long id, String descricao, boolean concluida) {
        this.id = id;
        this.descricao = descricao;
        this.concluida = concluida;
    }
    // Getters e Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public boolean isConcluida() { return concluida; }
    public void setConcluida(boolean concluida) { this.concluida = concluida; }
}
