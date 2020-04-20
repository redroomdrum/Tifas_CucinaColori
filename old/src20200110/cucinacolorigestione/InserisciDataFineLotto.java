/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cucinacolorigestione;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author p.buzzi
 */
public class InserisciDataFineLotto {
    public static void main(String[] args) {
        InserisciDataFineLotto idfl = new InserisciDataFineLotto();
        idfl.run();
    }
    
    public void run(){
        try {
            my.metodi.ConnessionePG con = new my.metodi.ConnessionePG("test-tifas");
            
            
            
            con.close();
        } catch (SQLException ex) {
            Logger.getLogger(InserisciDataFineLotto.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
