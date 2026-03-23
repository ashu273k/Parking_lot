import java.time.LocalDateTime;

public class Bill {
    private final String ticketId;
    private final LocalDateTime outTime;
    private final long billableHours;
    private final int hourlyRate;
    private final long amount;

    public Bill(String ticketId, LocalDateTime outTime, long billableHours, int hourlyRate, long amount) {
        this.ticketId = ticketId;
        this.outTime = outTime;
        this.billableHours = billableHours;
        this.hourlyRate = hourlyRate;
        this.amount = amount;
    }

    public String getTicketId() {
        return ticketId;
    }

    public LocalDateTime getOutTime() {
        return outTime;
    }

    public long getBillableHours() {
        return billableHours;
    }

    public int getHourlyRate() {
        return hourlyRate;
    }

    public long getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "ticketId='" + ticketId + '\'' +
                ", outTime=" + outTime +
                ", billableHours=" + billableHours +
                ", hourlyRate=" + hourlyRate +
                ", amount=" + amount +
                '}';
    }
}
