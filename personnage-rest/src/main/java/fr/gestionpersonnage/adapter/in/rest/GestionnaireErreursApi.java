package fr.gestionpersonnage.adapter.in.rest;

import fr.gestionpersonnage.application.SystemeInconnu;
import fr.gestionpersonnage.application.configurable.ConfigurationIntrouvable;
import fr.gestionpersonnage.application.configurable.ConflitConfiguration;
import fr.gestionpersonnage.application.creation.ConflitVersion;
import fr.gestionpersonnage.application.creation.CreationPersonnageIntrouvable;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.creation.OptionCreationDD52Inconnue;
import fr.gestionpersonnage.domain.anneauunique2.creation.CultureCreationInconnue;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GestionnaireErreursApi {
    @ExceptionHandler(ViolationRegles.class)
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    ProblemDetail ruleViolation(ViolationRegles error) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "RULE_VIOLATION", error.getMessage());
    }

    @ExceptionHandler(CreationPersonnageIntrouvable.class)
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    ProblemDetail notFound(CreationPersonnageIntrouvable error) {
        return problem(HttpStatus.NOT_FOUND, "CREATION_NOT_FOUND", error.getMessage());
    }

    @ExceptionHandler(ConflitVersion.class)
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    ProblemDetail conflict(ConflitVersion error) {
        return problem(HttpStatus.CONFLICT, "VERSION_CONFLICT", error.getMessage());
    }

    @ExceptionHandler(ConflitConfiguration.class)
    @SuppressWarnings("unused")
    ProblemDetail conflictConfiguration(ConflitConfiguration error) {
        return problem(HttpStatus.CONFLICT, "VERSION_CONFLICT", error.getMessage());
    }

    @ExceptionHandler(ConfigurationIntrouvable.class)
    @SuppressWarnings("unused")
    ProblemDetail configurationIntrouvable(ConfigurationIntrouvable error) {
        return problem(HttpStatus.NOT_FOUND, "CONFIGURATION_NOT_FOUND", error.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class, SystemeInconnu.class, CultureCreationInconnue.class, OptionCreationDD52Inconnue.class})
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    ProblemDetail malformedRequest() {
        return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Requête invalide : vérifier le JSON, les types et les valeurs du catalogue.");
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        problem.setProperty("code", code);
        return problem;
    }
}
