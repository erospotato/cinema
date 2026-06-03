@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Showtime showtime;

    @ManyToMany
    private List<Seat> seats;

    private double totalPrice;

    private boolean active = true;

    public Booking() {}

    // getters + setters
}