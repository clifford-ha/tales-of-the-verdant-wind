package cliffordha.totvw.attachment.record;

public interface MobRecord {
    String title();
    Object value();

    default String getFullValue() {
        return title() + ": " + value();
    }
}
