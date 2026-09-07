package com.jbl.api.bangla.qr.exception;

import java.util.Arrays;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.jbl.api.bangla.qr.common.model.JwtErrorResponse;
import com.jbl.api.bangla.qr.enums.ResponseStatus;

@RestControllerAdvice
public class GlobalCtlrAdvice {

	private static final Logger logger = LoggerFactory.getLogger(GlobalCtlrAdvice.class);

	private static final String APP_BASE_PACKAGE = "com.jbl.api.bangla.qr";

	@ExceptionHandler(NullPointerException.class)
	public ResponseEntity<?> globalExceptionHandler(Exception ex, WebRequest request) {
		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
				ResponseStatus.FOURZ0.getText(), ResponseStatus.FOURZ0.getValue());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<?> globalExceptionHandlerMediaType(Exception ex, WebRequest request) {

		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.FORBIDDEN,
				ResponseStatus.FOURZ15.getText(), ResponseStatus.FOURZ15.getValue());

		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(jwtErrorResponse);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<?> globalExceptionHandlerReadable(Exception ex, WebRequest request) {

		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
				ResponseStatus.FOURZ16.getText(), ResponseStatus.FOURZ16.getValue());

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(jwtErrorResponse);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<?> globalExceptionHandlerReadableRequestMethod(Exception ex, WebRequest request) {

		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.FORBIDDEN,
				ResponseStatus.FOURZ5.getText(), ResponseStatus.FOURZ5.getValue());

		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(jwtErrorResponse);
	}

	/**
	 * Catch-all for anything not handled by a more specific @ExceptionHandler above
	 * (e.g. unexpected failures bubbling up from FtHandleService's CBS/OFS call chain).
	 * Unwraps to the true root cause and pinpoints the first application stack frame
	 * so the log line names the exact class/method/line at fault, instead of the
	 * caller-visible symptom.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> globalExceptionHandlerGeneric(Exception ex, WebRequest request) {

		Throwable rootCause = ex;
		while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
			rootCause = rootCause.getCause();
		}

		StackTraceElement[] rootTrace = rootCause.getStackTrace();
		StackTraceElement origin = Arrays.stream(rootTrace)
				.filter(el -> el.getClassName().startsWith(APP_BASE_PACKAGE))
				.findFirst()
				.orElse(rootTrace.length > 0 ? rootTrace[0] : null);

		String originDescriptor = origin != null
				? origin.getClassName() + "." + origin.getMethodName() + "() line " + origin.getLineNumber()
				: "unknown origin";

		String correlationId = UUID.randomUUID().toString().substring(0, 8);

		logger.error(
				"[{}] Unhandled exception :: rootCause={} :: origin={} :: rootMessage={}",
				correlationId, rootCause.getClass().getName(), originDescriptor, rootCause.getMessage(), ex);

		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
				ResponseStatus.FIVEZ0.getText() + " (" + rootCause.getClass().getSimpleName() + ") [Ref: "
						+ correlationId + "]",
				ResponseStatus.FIVEZ0.getValue());

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(jwtErrorResponse);
	}

}
