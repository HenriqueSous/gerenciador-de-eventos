package com.ifba.sistema.model;

public class Workshop extends Atividade{
    private String requisitosFerramenta;

    public Workshop(String nome, String local, String horario, int duracaoMinutos, Ministrante ministrante, Evento evento, int capacidadeMaxima, String requisitosFerramenta) {
        super(nome, local, horario, duracaoMinutos, ministrante, evento, capacidadeMaxima);
        this.requisitosFerramenta = requisitosFerramenta;
    }

    @Override
    public void exibirAtividade(String indentacao) {
        System.out.println(indentacao + "[WORKSHOP] " + getNome());
        System.out.println(indentacao + "Local: " + getLocal() + " | Horário: " + getHorario() + " (" + getDuracaoMinutos() + " min)");
        System.out.println(indentacao + getMinistrante().getDescricao());
        System.out.println(indentacao + "Ferramenta requisitada: " + requisitosFerramenta + " | Vagas: " + getVagasDisponiveis() + "/" + getCapacidadeMaxima());
    }

    public String getRequisitosFerramenta() {
        return requisitosFerramenta;
    }

    @Override
    public void exibirAtividade() {
    System.out.println("Tipo: Workshop");
    System.out.println("Nome: " + getNome());
    System.out.println("Local: " + getLocal());
    System.out.println("Horário: " + getHorario());
    System.out.println("Duração: " + getDuracaoMinutos() + " min");
    System.out.println("Ministrante: " + getMinistrante().getNome());
    System.out.println("Ferramenta requisitada: " + requisitosFerramenta);
    }
}
