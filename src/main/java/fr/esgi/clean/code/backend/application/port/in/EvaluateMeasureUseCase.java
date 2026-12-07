package fr.esgi.clean.code.backend.application.port.in;

import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.review.Evaluation;
import fr.esgi.clean.code.backend.domain.review.Measure;

public interface EvaluateMeasureUseCase {

    Evaluation evaluateMeasure(CardId cardId, Measure measure);
}
