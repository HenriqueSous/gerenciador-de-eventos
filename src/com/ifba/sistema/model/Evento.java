package com.ifba.sistema.model;

import java.util.ArrayList;
import java.util.List;

public class Evento implements Inscrevivel{
    private static final int MAX_ATIVIDADES = 10;

    private String nome;
    private Integer capacidadeMaxima;
    private final List<Participante> participantes = new ArrayList<>();
    private final List<Atividade> atividades = new ArrayList<>();

    public Evento(String nome, int capacidadeMaxima) {
        this.nome = nome;
        this.capacidadeMaxima = Math.max(capacidadeMaxima, 0);
    }

    public boolean adicionarAtividade(Atividade atividade) {
        if (atividade == null || atividades.size() >= MAX_ATIVIDADES) {
            return false;
        }
        return this.atividades.add(atividade);
    }

    @Override
    public boolean cadastrarParticipante(Participante participante) {
        if (participante == null || getVagasDisponiveis() <= 0 || isParticipanteInscrito(participante)) {
            return false;
        }
        return this.participantes.add(participante);
    }

    @Override
    public boolean isParticipanteInscrito(Participante participante) {
        if (participante == null) {
            return false;
        }
        return buscarParticipante(participante.getCpf()) != null;
    }

    @Override
    public int getVagasDisponiveis() {
        return this.capacidadeMaxima - participantes.size();
    }

    public Double getPercentualOcupacao() {
        if (this.capacidadeMaxima == 0) {
            return null;
        }
        return 100.0 * participantes.size() / this.capacidadeMaxima;
    }

    public Participante buscarParticipante(String cpf) {
        return buscarParticipanteRecursivo(cpf, 0);
    }

    private Participante buscarParticipanteRecursivo(String cpf, int indice) {
        if (indice >= participantes.size()) {
            return null;
        }
        Participante participante = participantes.get(indice);
        if (participante.getCpf().equals(cpf)) {
            return participante;
        }
        return buscarParticipanteRecursivo(cpf, indice + 1);
    }

    public void listarAtividadesRecursivo(int indice) {
        if (indice < 0 || indice >= atividades.size()) {
            return;
        }
        atividades.get(indice).exibirHierarquiaRecursivo(0);
        listarAtividadesRecursivo(indice + 1);
    }

    public String getNome() { return nome; }
    public int getCapacidadeMaxima() { return capacidadeMaxima; }
    public List<Participante> getParticipantes() { return List.copyOf(participantes); }
    public List<Atividade> getAtividades() { return List.copyOf(atividades); }
}
