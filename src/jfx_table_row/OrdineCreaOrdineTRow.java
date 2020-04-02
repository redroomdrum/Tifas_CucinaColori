package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class OrdineCreaOrdineTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty qta = new SimpleStringProperty("");
    private String fornitore = "";
    private ImageColumn img = new ImageColumn();

    public String getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore = fornitore;
    }
    
    public String getCodice()
    {
	return codice.get();
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public String getNome()
    {
	return nome.get();
    }

    public void setNome(String nome)
    {
	this.nome.set(nome);
    }

    public String getQta()
    {
	return qta.get();
    }

    public void setQta(String qta)
    {
	this.qta.set(qta);
    }

    public ImageColumn getImg()
    {
	return img;
    }

    public void setImg(ImageColumn img)
    {
	this.img = img;
    }
}