package br.com.overload.treinoservice.exception;

import br.com.overload.treinoservice.constants.Mensagens;
import br.com.overload.treinoservice.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final String servico;

    public GlobalExceptionHandler(@Value("${spring.application.name}") String servico) {
        this.servico = servico;
    }

    @ExceptionHandler(NomeJaUtilizadoException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoNomeJaUtilizadoException(NomeJaUtilizadoException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(409, e.getMessage(), request.getRequestURI(), "NOME_JA_UTILIZADO");

        log.warn("O nome utilizado pelo usuário ja está em uso em {}", request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(TreinoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoTreinoNaoEncontradoException(TreinoNaoEncontradoException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(404, e.getMessage(), request.getRequestURI(), "TREINO_NAO_ENCONTRADO");

        log.debug("Treino não encontrado em {}", request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request){
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(" "));

        ErrorResponseDTO errorResponseDTO = createDTO(400, mensagem, request.getRequestURI(), "CORPO_DTO_REPROVADO");

        log.warn("Corpo do DTO fora dos padrões em {}", request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(400, Mensagens.REQUISICAO_MAL_FORMATADA, request.getRequestURI(), "CORPO_JSON_REPROVADO");

        log.warn("Json da requisição inválido ou mal formatado em {}", request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoMissingRequestHeaderException(MissingRequestHeaderException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(400, Mensagens.IDENTIFICACAO_AUSENTE, request.getRequestURI(), "HEADER_AUSENTE");

        log.warn("Identificação do usuário ausente na requisição em {}", request.getRequestURI(), e);

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(400, String.format(Mensagens.PARAMETRO_INVALIDO, e.getName()), request.getRequestURI(), "PARAMETRO_INVALIDO");

        log.warn("O parâmetro '{}' possui um valor inválido em {}", e.getName(), request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoDataIntegrityViolationException(DataIntegrityViolationException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(409, Mensagens.INTEGRIDADE_DE_DADOS_VIOLADA, request.getRequestURI(), "INTEGRIDADE_DE_DADOS_VIOLADA");

        log.warn("A operação conflita com dados já existentes em {}", request.getRequestURI(), e);

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoNoResourceFoundException(NoResourceFoundException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(404, Mensagens.ROTA_NAO_ENCONTRADA, request.getRequestURI(), "ROTA_NAO_ENCONTRADA");

        log.warn("Essa rota não foi encontrada em {}", request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(405, String.format(Mensagens.METODO_NAO_SUPORTADO, e.getMessage()), request.getRequestURI(), "METODO_NAO_SUPORTADO");

        log.info("Esse tipo de metodo Http {} não é suportado em {}", e.getMethod(), request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(415, Mensagens.TIPO_CONTEUDO_NAO_SUPORTADO, request.getRequestURI(), "TIPO_CONTEUDO_NAO_SUPORTADO");

        log.warn("Esse tipo de midia não é suportado em {}", request.getRequestURI());

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> tratamentoException(Exception e, HttpServletRequest request){
        ErrorResponseDTO errorResponseDTO = createDTO(500, Mensagens.ERRO_INESPERADO, request.getRequestURI(), "ERRO_INESPERADO");

        log.error("Erro inesperado em {}", request.getRequestURI(), e);

        return new ResponseEntity<>(errorResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ErrorResponseDTO createDTO(int status, String mensagem, String path, String codigo){
        return new ErrorResponseDTO(status, mensagem, servico, Instant.now(), path, codigo);
    }

}
