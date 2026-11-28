

package com.assessiq.service;

import com.assessiq.entity.Question;
import org.springframework.stereotype.Service;

@Service
public class AdaptiveQuestionService {

    public Question.Difficulty calculateNextDifficulty(
            Question.Difficulty currentDifficulty,
            boolean isCorrect) {

        if (currentDifficulty == null) {
            return Question.Difficulty.MEDIUM;
        }

        switch (currentDifficulty) {

            case EASY:
                return isCorrect
                        ? Question.Difficulty.MEDIUM
                        : Question.Difficulty.EASY;

            case MEDIUM:
                return isCorrect
                        ? Question.Difficulty.HARD
                        : Question.Difficulty.EASY;

            case HARD:
                return isCorrect
                        ? Question.Difficulty.HARD
                        : Question.Difficulty.MEDIUM;

            default:
                return Question.Difficulty.MEDIUM;
        }
    }
}
