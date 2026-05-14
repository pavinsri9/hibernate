package com.pavin.DBconnection.Model;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class Alien
{
    private int ID;
    private String Name;
    private  String Tech;

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getTech() {
        return Tech;
    }

    public void setTech(String tech) {
        Tech = tech;
    }

    @Override
    public String toString() {
        return "Alien{" +
                "ID=" + ID +
                ", Name='" + Name + '\'' +
                ", Tech='" + Tech + '\'' +
                '}';
    }
}
