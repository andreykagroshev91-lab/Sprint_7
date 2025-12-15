public class CancelOrderRequest {
    private final int track;

    public CancelOrderRequest(int track) {
        this.track = track;
    }

    public int getTrack() {
        return track;
    }
}