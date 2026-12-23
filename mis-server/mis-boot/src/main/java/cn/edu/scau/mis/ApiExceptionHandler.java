package cn.edu.scau.mis;
import cn.edu.scau.mis.common.ApiResponse;
import cn.edu.scau.mis.common.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(BusinessException.class) public ResponseEntity<ApiResponse<Void>> business(BusinessException e){return ResponseEntity.status(e.getStatus()).body(ApiResponse.error(e.getStatus(),e.getMessage()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ApiResponse<Void>> invalid(MethodArgumentNotValidException e){return ResponseEntity.badRequest().body(ApiResponse.error(400,"请求参数校验失败"));}
 @ExceptionHandler(Exception.class) public ResponseEntity<ApiResponse<Void>> unknown(Exception e){e.printStackTrace();return ResponseEntity.internalServerError().body(ApiResponse.error(500,"服务器内部错误"));}
}

