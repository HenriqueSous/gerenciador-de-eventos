package com.ifba.sistema.service;

import com.ifba.sistema.model.Atividade;
import com.ifba.sistema.model.Evento;
import com.ifba.sistema.model.Inscrevivel;
import com.ifba.sistema.model.Participante;

public class GerenciadorService {
    private Evento[] eventos;
    private int indiceEvento;

    public GerenciadorService() {
        this.eventos = new Evento[10];
        this.indiceEvento = 0;
    }

    public boolean criarEvento(Evento evento) {
        if (evento == null || indiceEvento >= eventos.length) {
            return false;
        }
        eventos[indiceEvento] = evento;
        indiceEvento++;
        return true;
    }

    public boolean realizarInscricao(Inscrevivel alvo, Participante participante) {
        if (alvo == null || participante == null) {
            return false;
        }
        if (isCpfInvalido(participante.getCpf()) || !isEmailValido(participante.getEmail())) {
            return false;
        }
        return alvo.cadastrarParticipante(participante);
    }

    public boolean inscreverParticipanteEmAtividade(Atividade atividade, String cpf) {
        if (atividade == null || cpf == null) {
            return false;
        }
        Evento evento = atividade.getEvento();
        Participante participante = evento.buscarParticipante(cpf);
        if (participante == null) {
            return false;
        }
        return realizarInscricao(atividade, participante);
    }

    public boolean adicionarAtividade(Atividade atividade) {
        if (atividade == null) {
            return false;
        }

        if (ValidadorCadastroAtividade.validarAtividade(atividade)) {
            return atividade.getEvento().adicionarAtividade(atividade);
        }

        return false;
    }

    public boolean adicionarSubAtividade(Atividade atividadePai, Atividade subAtividade) {
        if (ValidadorCadastroAtividade.validarSubAtividade(atividadePai, subAtividade)) {
            return atividadePai.adicionarSubAtividade(subAtividade);
        }
        return false;
    }

    private static boolean isCpfInvalido(String cpf) {
        return cpf == null || !cpf.matches("\\d{11}");
    }

    private boolean isEmailValido(String email) {
        return email != null && email.contains("@");
    }

    private static class ValidadorCadastroAtividade {
        public static boolean validarAtividade(Atividade atividade) {
            Evento evento = atividade.getEvento();

            if (evento == null || atividade.getMinistrante() == null) {
                return false;
            }

            if (isCpfInvalido(atividade.getMinistrante().getCpf())) {
                return false;
            }
            if (verificarConflitosEntreAtividades(evento, atividade)) {
                return false;
            }
            return !verificarConflitoMinistrante(evento, atividade);
        }

        public static boolean validarSubAtividade(Atividade atividadePai, Atividade subAtividade) {
            if (atividadePai == null || subAtividade == null || subAtividade.getMinistrante() == null) {
                return false;
            }

            if (atividadePai.equals(subAtividade)) {
                return false;
            }

            if (atividadePai.getEvento() != subAtividade.getEvento()) {
                return false;
            }

            return !isCpfInvalido(subAtividade.getMinistrante().getCpf());
        }

        private static boolean verificarConflitosEntreAtividades(Evento evento, Atividade atividade) {
            for (Atividade atv : evento.getAtividades()) {
                if (atv != null) {
                    if (atv.getLocal().equalsIgnoreCase(atividade.getLocal()) && atv.getHorario().equalsIgnoreCase(atividade.getHorario())) {
                        return true;
                    }
                }
            }
            return false;
        }

        private static boolean verificarConflitoMinistrante(Evento evento, Atividade novaAtividade) {
            for (Atividade atv : evento.getAtividades()) {
                if (atv != null) {
                    if (atv.getMinistrante().getCpf().equals(novaAtividade.getMinistrante().getCpf()) &&
                            atv.getHorario().equalsIgnoreCase(novaAtividade.getHorario())) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    public Evento[] getEventos() {
        return eventos;
    }
}
