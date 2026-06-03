@Entity
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rowIndex;
    private int colIndex;
    private char rowLabel;
    private int number;

    @Enumerated(EnumType.STRING)
    private SeatType type;

    public Seat() {}

    public Seat(int rowIndex, int colIndex, char rowLabel, int number, SeatType type) {
        this.rowIndex = rowIndex;
        this.colIndex = colIndex;
        this.rowLabel = rowLabel;
        this.number = number;
        this.type = type;
    }
}