document.addEventListener("DOMContentLoaded", () => {
    const seatForm = document.querySelector("[data-seat-form]");
    if (seatForm) {
        const count = document.querySelector("[data-seat-count]");
        const total = document.querySelector("[data-seat-total]");
        const price = Number(seatForm.dataset.price || 0);
        const vipPrice = Number(seatForm.dataset.vipPrice || price);

        const updateSeats = () => {
            const selected = Array.from(seatForm.querySelectorAll("input[name='seatIds']:checked"));
            const sum = selected.reduce((acc, input) => {
                return acc + (input.dataset.type === "VIP" ? vipPrice : price);
            }, 0);

            if (count) count.textContent = selected.length.toString();
            if (total) total.textContent = sum.toFixed(2);
        };

        seatForm.addEventListener("change", updateSeats);
        updateSeats();
    }
});
