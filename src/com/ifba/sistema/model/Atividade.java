package com.ifba.sistema.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Atividade implements Inscrevivel{
    private static final int MAX_SUBATIVIDADES = 5;

    private String nome;
    private String local;
    private String horario;
    private int duracaoMinutos;
    private Ministrante ministrante;
    private Evento evento;
    private Integer capacidadeMaxima;
    private final List<Participante> inscritos = new ArrayList<>();
    private final List<Atividade> subAtividades = new ArrayList<>();

    public Atividade(String nome, String local, String horario, int duracaoMinutos, Ministrante ministrante, Evento evento, int capacidadeMaxima) {
        this.nome = nome;
        this.local = local;
        this.horario = horario;
        this.duracaoMinutos = duracaoMinutos;
        this.ministrante = ministrante;
        this.evento = evento;
        this.capacidadeMaxima = Math.max(capacidadeMaxima, 0);
    }

    @Override
    public boolean cadastrarParticipante(Participante participante) {
        if (participante == null || getVagasDisponiveis() <= 0 || isParticipanteInscrito(participante)) {
            return false;
        }
        if (evento == null || !evento.isParticipanteInscrito(participante)) {
            return false;
        }
        return this.inscritos.add(participante);
    }

    @Override
    public boolean isParticipanteInscrito(Participante participante) {
        if (participante == null) {
            return false;
        }
        for (Participante inscrito : inscritos) {
            if (inscrito.getCpf().equals(participante.getCpf())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getVagasDisponiveis() {
        return this.capacidadeMaxima - inscritos.size();
    }

    public boolean adicionarSubAtividade(Atividade subAtividade) {
        if (subAtividade == null || subAtividades.size() >= MAX_SUBATIVIDADES) {
            return false;
        }

        if (subAtividade.contemNaHierarquia(this)) {
            return false;
        }

        return this.subAtividades.add(subAtividade);
    }

    public void exibirHierarquiaRecursivo(int nivel) {
        String indentacao = "   ".repeat(nivel);
        System.out.println(indentacao + "--------------------------------");
        exibirAtividade(indentacao);

        for (Atividade subAtividade : subAtividades) {
            subAtividade.exibirHierarquiaRecursivo(nivel + 1);
        }
    }

    private boolean contemNaHierarquia(Atividade alvo) {
        if (this == alvo) {
            return true;
        }

        for (Atividade subAtividade : this.subAtividades) {
            if (subAtividade.contemNaHierarquia(alvo)) {
                return true;
            }
        }
        return false;
    }

    public abstract void exibirAtividade(String indentacao);

    public String getNome() { return nome; }
    public String getLocal() { return local; }
    public String getHorario() { return horario; }
    public int getDuracaoMinutos() { return duracaoMinutos; }
    public Ministrante getMinistrante() { return ministrante; }
    public Evento getEvento() { return evento; }
    public int getCapacidadeMaxima() { return capacidadeMaxima; }
    public List<Participante> getInscritos() { return List.copyOf(inscritos); }
    public List<Atividade> getSubAtividades() { return List.copyOf(subAtividades); }
}
