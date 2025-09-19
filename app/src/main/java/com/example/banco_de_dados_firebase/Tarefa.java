package com.example.banco_de_dados_firebase;

public class Tarefa {
    private String texto;// texto da tarefa
    private boolean concluida;// status da tarefa

    public Tarefa(String texto) {
        this.texto = texto;// define o texto da tarefa
        this.concluida = false;// define o status da tarefa como falsa
    }

    public String getTexto() {
        return texto;// retorna o texto da tarefa
    }

    public boolean isConcluida() {
        return concluida;// retorna o status da tarefa
    }

    public void setConcluida(boolean concluida) {
        this.concluida = concluida;// define o status da tarefa
    }
}
