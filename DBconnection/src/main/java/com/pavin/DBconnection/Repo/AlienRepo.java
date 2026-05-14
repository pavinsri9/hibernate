package com.pavin.DBconnection.Repo;

import com.pavin.DBconnection.Model.Alien;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


@Repository
public class AlienRepo
{
     private JdbcTemplate template;

    public JdbcTemplate getTemplate() {
        return template;
    }

    @Autowired
    public void setTemplate(JdbcTemplate template) {
        this.template = template;
    }

    public void save(Alien alien)
     {
         String sql = "insert into alien (ID,Name,Tech) values(?,?,?)";
         int row = template.update(sql,alien.getID(),alien.getName(),alien.getTech());

         System.out.println(row+" row affected");

     }

     public List<Alien> finalAll()
     {

         String sql = "select * from alien";

         RowMapper<Alien> mapper = new RowMapper<Alien>() {
             @Override
             public Alien mapRow(ResultSet rs, int rowNum) throws SQLException {

                 Alien a = new Alien();

                 a.setID(rs.getInt(1));
                 a.setName(rs.getString(2));
                 a.setTech(rs.getString(3));



                 return a;
             }
         };

         List <Alien> aliens = template.query(sql,mapper);
         return aliens;
     }
}
