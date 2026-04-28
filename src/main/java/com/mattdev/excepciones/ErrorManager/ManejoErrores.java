package com.mattdev.excepciones.ErrorManager;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// ControllerAdvice:
// Se aplica una logica globar a todos los controladores.
@ControllerAdvice
public class ManejoErrores {

    // Metodo para manegar un error en cuestión, en este caso ArithmeticException
    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<String> handlerArithmeticException (ArithmeticException ERROR){
        return new ResponseEntity<>("ERROR: Division entre cero no permitida.", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NumberFormatException.class)
    public ResponseEntity<String> handlerNumberFormatException (NumberFormatException ERROR){
        return new ResponseEntity<>("ERROR: Debe ingresar un número para poder dividir.", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<String> handlerNullPointerException (NullPointerException ERROR){
        return new ResponseEntity<>("ERROR: El valor de la variable no debe ser null.", HttpStatus.BAD_REQUEST);
    }

}
