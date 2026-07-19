package lk.webpoint.entity;

public class Supplier {
    private int id;
    private String companyname;
    private String contact;
    private String email;
    private String note;

    // Constructors
    public Supplier() {}

    public Supplier(int id, String companyname, String contact, String email, String note) {
        this.id = id;
        this.companyname = companyname;
        this.contact = contact;
        this.email = email;
        this.note = note;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCompanyname() {
        return companyname;
    }

    public void setCompanyname(String companyname) {
        this.companyname = companyname;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}