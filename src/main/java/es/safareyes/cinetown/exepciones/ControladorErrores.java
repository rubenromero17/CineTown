package es.safareyes.cinetown.exepciones;
import java.net.URI;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class ControladorErrores {

    // 404 - no encuentra al buscar
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail handleNotFound(RecursoNoEncontradoException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request);
    }

    // 422 - no se cumplen reglas de negocio
    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail handleReglaNegocio(ReglaNegocioException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio incumplida", ex.getMessage(), request);
    }

    // 409 - conflictos con el estado de algunos datos
    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail handleConflicto(ConflictoException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.CONFLICT, "Conflicto", ex.getMessage(), request);
    }

    // 400 - errores co los @VALID
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errores = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        err -> err.getDefaultMessage() != null ? err.getDefaultMessage() : "Valor no válido",
                        (msg1, msg2) -> msg1 + "; " + msg2
                ));

        ProblemDetail problem = buildProblem(HttpStatus.BAD_REQUEST, "Error de validación",
                "Uno o más campos de la petición no son válidos.", request);
        problem.setProperty("errores", errores);
        return problem;
    }

    // 400 - errores en rutas
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Parámetro no válido", ex.getMessage(), request);
    }

    // 400 - falta de parametros obligatorios
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Parámetro obligatorio ausente",
                "Falta el parámetro obligatorio: '" + ex.getParameterName() + "'.", request);
    }

    // 400 - parametro mal puesto
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Tipo de parámetro incorrecto",
                "El parámetro '" + ex.getName() + "' tiene un formato no válido.", request);
    }

    // 400 - json mal hecho
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Cuerpo de petición no legible",
                "El JSON está mal formado o contiene algún valor con formato/tipo incorrecto.", request);
    }

    // 500 - Captura genérica para evitar filtrar trazas internas
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {}: ", request.getRequestURI(), ex);
        return buildProblem(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor",
                "Ha ocurrido un error inesperado. Inténtalo de nuevo más tarde.", request);
    }

    private ProblemDetail buildProblem(HttpStatus status, String title, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        return problem;
    }
}