
@Data
public class PageFilter {
    private int page = 0;
    private int size = 25;
    private String orderBy = "points";
    private boolean ascending = false;
    private String search = "";
}