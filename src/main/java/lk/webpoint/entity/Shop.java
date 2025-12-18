package lk.webpoint.entity;

public class Shop {
    private String id; // Add this field for MongoDB ID
    private String shopname;
    private String owner;
    private String address;
    private String phone1;
    private String phone2;
    private String opentime;
    private String closetime;
    private String verifycode;

    public Shop() {}

    // Update constructor to include id parameter
    public Shop(String id, String shopname, String owner, String address, String phone1, String phone2, String opentime, String closetime, String verifycode) {
        this.id = id;
        this.shopname = shopname;
        this.owner = owner;
        this.address = address;
        this.phone1 = phone1;
        this.phone2 = phone2;
        this.opentime = opentime;
        this.closetime = closetime;
        this.verifycode = verifycode;
    }

    // Add getter and setter for id
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getShopname() { return shopname; }
    public void setShopname(String shopname) { this.shopname = shopname; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone1() { return phone1; }
    public void setPhone1(String phone1) { this.phone1 = phone1; }

    public String getPhone2() { return phone2; }
    public void setPhone2(String phone2) { this.phone2 = phone2; }

    public String getOpentime() { return opentime; }
    public void setOpentime(String opentime) { this.opentime = opentime; }

    public String getClosetime() { return closetime; }
    public void setClosetime(String closetime) { this.closetime = closetime; }

    public String getVerifycode() { return verifycode; }
    public void setVerifycode(String verifycode) { this.verifycode = verifycode; }

    @Override
    public String toString() {
        return "Shop{" +
                "id='" + id + '\'' +
                ", shopname='" + shopname + '\'' +
                ", owner='" + owner + '\'' +
                ", address='" + address + '\'' +
                ", phone1='" + phone1 + '\'' +
                ", phone2='" + phone2 + '\'' +
                ", opentime='" + opentime + '\'' +
                ", closetime='" + closetime + '\'' +
                ", verifycode='" + verifycode + '\'' +
                '}';
    }
}