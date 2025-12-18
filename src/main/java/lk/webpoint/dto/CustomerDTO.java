package lk.webpoint.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDTO {

    private int id; // Move id to the top
    private String name;
    private String address;
    private String nic;
    private String contact;

//    public CustomerDTO(int id, String name, String address, String nic, String contact) {
//        this.id = id;
//        this.name = name;
//        this.address = address;
//        this.nic = nic;
//        this.contact = contact;
//    }
}


