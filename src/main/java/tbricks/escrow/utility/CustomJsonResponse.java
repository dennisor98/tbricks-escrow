package tbricks.escrow.utility;


import lombok.Data;

@Data
public class CustomJsonResponse<T> {
    private String message;
    private T data;
    private boolean success;


    public CustomJsonResponse(String message,Boolean success,T data){
        this.data = data;
        this.message =  message;
        this.success =  success;
    }

    public CustomJsonResponse(String message,Boolean success){
        this.message =  message;
        this.success =  success;
    }



    public static <T> CustomJsonResponse<T> success(String message,T data) {
        return new CustomJsonResponse<>(message,true, data);
    }

    public static <T> CustomJsonResponse<T> error(String message) {
        return new CustomJsonResponse<>(message,false);
    }





}
