package ma.amrani.catalogservice.services;

public class BrandNotFoundException extends RuntimeException {
    public BrandNotFoundException(String msg){
        super(msg);
    }
}
