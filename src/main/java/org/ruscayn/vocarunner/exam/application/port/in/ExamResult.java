package org.ruscayn.vocarunner.exam.application.port.in;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.ruscayn.vocarunner.exam.domain.Exam;
import org.ruscayn.vocarunner.exam.domain.GradingResult;
import org.ruscayn.vocarunner.exam.domain.WrongQuestion;
import org.ruscayn.vocarunner.word.domain.CatalogWord;
import org.ruscayn.vocarunner.word.domain.WordCatalog;

public record ExamResult(
        UUID examId,
        String level,
        String groupName,
        int questionCount,
        int correctCount,
        int score,
        Instant retentionDeadline,
        long retentionMinutes,
        List<WrongItem> wrongItems
) {

    public static ExamResult of(Exam exam, WordCatalog wordCatalog, Duration resultRetention) {
        GradingResult gradingResult = exam.getGradingResult();
        return new ExamResult(exam.getId(), exam.getLevel().name(), exam.getLevel().getGroupName(),
                exam.getQuestionCount(), gradingResult.correctCount(), gradingResult.score(),
                exam.getTime().retentionDeadline(resultRetention), resultRetention.toMinutes(),
                wrongItems(exam, wordCatalog));
    }

    private static List<WrongItem> wrongItems(Exam exam, WordCatalog wordCatalog) {
        return exam.getWrongQuestions().stream()
                .map(wrongQuestion -> WrongItem.of(wrongQuestion, wordCatalog))
                .toList();
    }

    public String retentionText() {
        return retentionMinutes % 60 == 0 ? (retentionMinutes / 60) + "시간" : retentionMinutes + "분";
    }

    public long timeoutCount() {
        return wrongItems.stream().filter(WrongItem::timeout).count();
    }

    public long incorrectCount() {
        return wrongItems.size() - timeoutCount();
    }

    public record WrongItem(int no, String prompt, String promptSub, String selectedText, String answerText,
                            String headword, boolean timeout) {

        static WrongItem of(WrongQuestion wrongQuestion, WordCatalog wordCatalog) {
            CatalogWord answer = wordCatalog.get(wrongQuestion.answerOptionId());
            return new WrongItem(wrongQuestion.no(), answer.headword(), answer.headwordSub(),
                    selectedText(wrongQuestion, wordCatalog), answer.optionText(), answer.headword(),
                    wrongQuestion.isTimeout());
        }

        private static String selectedText(WrongQuestion wrongQuestion, WordCatalog wordCatalog) {
            if (wrongQuestion.isTimeout()) {
                return null;
            }
            return wordCatalog.get(wrongQuestion.selectedOptionId()).optionText();
        }

    }

}
