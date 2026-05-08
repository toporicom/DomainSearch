package ru.mirea.kt.ribo.domainsearch;

public class Domain {
    private String domain;
    private String create_date;
    private String update_date;
    private String country;

    public Domain(String domain, String create_date, String update_date, String country) {
        this.domain = domain;
        this.create_date = create_date;
        this.update_date = update_date;
        this.country = country;
    }
}
