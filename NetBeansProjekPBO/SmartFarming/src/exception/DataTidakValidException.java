package exception;

public class DataTidakValidException extends RuntimeException {
    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
