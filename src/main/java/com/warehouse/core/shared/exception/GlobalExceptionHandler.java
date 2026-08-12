package com.warehouse.core.shared.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(InsufficientStockException.class)
	public ProblemDetail handleInsufficientStock(InsufficientStockException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
		pd.setTitle("Stock insuficiente");
		pd.setDetail(ex.getMessage());
		return pd;
	}

	@ExceptionHandler(BusinessException.class)
	public ProblemDetail handleBusiness(BusinessException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
		pd.setTitle("Operación no permitida");
		pd.setDetail(ex.getMessage());
		return pd;
	}

	@ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
	public ProblemDetail handleAuth(AuthenticationException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
		pd.setTitle("No autorizado");
		pd.setDetail("Credenciales inválidas");
		return pd;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
		pd.setTitle("Solicitud inválida");
		pd.setDetail("Uno o más campos no superaron la validación");
		List<Map<String, Object>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
				.map(GlobalExceptionHandler::toFieldError)
				.toList();
		pd.setProperty("fieldErrors", fieldErrors);
		return pd;
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpected(Exception ex) {
		ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
		pd.setTitle("Error interno del servidor");
		pd.setDetail("Ha ocurrido un error inesperado");
		return pd;
	}

	private static Map<String, Object> toFieldError(FieldError error) {
		Map<String, Object> entry = new LinkedHashMap<>();
		entry.put("field", error.getField());
		entry.put("message", error.getDefaultMessage());
		return entry;
	}
}