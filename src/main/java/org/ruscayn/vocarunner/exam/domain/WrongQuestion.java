package org.ruscayn.vocarunner.exam.domain;

public record WrongQuestion(int no, long answerOptionId, Long selectedOptionId) {

    public boolean isTimeout() {
        return selectedOptionId == null;
    }

}
