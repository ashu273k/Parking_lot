Multilevel-Parking System
1. Multiple floor with entry & exit gate
2. Every floor has same parking slots
3. 3 types of lot
    - small (2 wheeler)
    - medium 
    - large
4. we have one api generateParkingTicket(vehicle_detail, in_time, slot_type, entry_gate_id) -> Parking ticket
5. Parking ticket consist of 
    - vehicle_detail
    - in_time
    - entry_gate_id
    - assigned_slot (Nearest to the entry gate)
6. Another api generateBill(ParkingTicket parkingTicket, out_time) -> amount to be paid
7. availaibility of slots -> showStatus()
8. Input for object creation
  - no. of floors
  - function every floor -> no of slot with type
  - entry gate
  - gate-slot distance