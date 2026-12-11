package banking.app;

final class RouteDtos {
    private RouteDtos() {}
    record View(String id,String publicPath,String targetService) {}
}
