package tinture.table_row;

import javafx.beans.property.SimpleStringProperty;
import metodiFX.jfx.beans.ImageColumnProperty;

public class TINT_Ordine_TinturaTRow
{
	private int barcode = -1;
	private int num_prog = -1;

	private final SimpleStringProperty carica = new SimpleStringProperty("");
	private final SimpleStringProperty id_tint = new SimpleStringProperty("");
	private final SimpleStringProperty cliente = new SimpleStringProperty("");
	private final SimpleStringProperty dispo = new SimpleStringProperty("");
	private final SimpleStringProperty articolo = new SimpleStringProperty("");
	private final SimpleStringProperty colore = new SimpleStringProperty("");
	private final SimpleStringProperty bagno = new SimpleStringProperty("");
	private final SimpleStringProperty metri = new SimpleStringProperty("");
	private final SimpleStringProperty ricetta = new SimpleStringProperty("");
	private final SimpleStringProperty ordine = new SimpleStringProperty("");
	private final SimpleStringProperty uff_tint = new SimpleStringProperty("");
	private final SimpleStringProperty dataUffTint = new SimpleStringProperty("");
	private final SimpleStringProperty pesatura = new SimpleStringProperty("");
	private final SimpleStringProperty sciogli = new SimpleStringProperty("");
	private ImageColumnProperty imgUffTint = new ImageColumnProperty();
	private ImageColumnProperty imgPesatura = new ImageColumnProperty();
	private ImageColumnProperty imgSciogli = new ImageColumnProperty();
	public ImageColumnProperty getImgPesatura()	{		return imgPesatura;	}
	public void setImgPesatura(ImageColumnProperty imgPesatura)	{		this.imgPesatura = imgPesatura;	}
	public ImageColumnProperty getImgUffTint()	{		return imgUffTint;	}
	public void setImgUffTint(ImageColumnProperty imgUffTint)	{		this.imgUffTint = imgUffTint;	}
	public ImageColumnProperty getIimgSciogli()	{		return imgSciogli;	}
	public void setImgSciogli(ImageColumnProperty imgSciogli)	{		this.imgSciogli = imgSciogli;	}
	
	
	
	public int getBarcode()
	{
		return barcode;
	}
	
	public void setBarcode(int barcode)
	{
		this.barcode = barcode;
	}
	
	public int getNum_prog()
	{
		return num_prog;
	}
	
	public void setNum_prog(int num_prog)
	{
		this.num_prog = num_prog;
	}
	
	
	public SimpleStringProperty getCaricaProp()
	{
		return carica;
	}
	
	public SimpleStringProperty getClienteProp()
	{
		return cliente;
	}
	
	public SimpleStringProperty getDispoProp()
	{
		return dispo;
	}
	
	public SimpleStringProperty getArticoloProp()
	{
		return articolo;
	}
	
	public SimpleStringProperty getColoreProp()
	{
		return colore;
	}
	
	public SimpleStringProperty getBagnoProp()
	{
		return bagno;
	}
	
	public SimpleStringProperty getMetriProp()
	{
		return metri;
	}
	
	public SimpleStringProperty getId_TintProp() 	{ 		return id_tint;	}
	
	public SimpleStringProperty getUff_TintProp()
	{
		return uff_tint;
	}
	
	public SimpleStringProperty getPesaturaProp()
	{
		return pesatura;
	}
	
	public SimpleStringProperty getSciogliProp()
	{
		return sciogli;
	}
	
	public SimpleStringProperty getRicettaProp() 	{ 		return ricetta;	}
	
	public SimpleStringProperty getDataUffTintProp() 	{ 		return dataUffTint;	}
	
	public SimpleStringProperty getOrdineProp()
	{
		return ordine;
	}
	
	public String getCarica()
	{
		return carica.get();
	}
	
	public String getCliente()
	{
		return cliente.get();
	}
	
	public String getDispo()
	{
		return dispo.get();
	}
	
	public String getArticolo()
	{
		return articolo.get();
	}
	
	public String getColore()
	{
		return colore.get();
	}
	
	public String getBagno()
	{
		return bagno.get();
	}
	
	public String getMetri()
	{
		return metri.get();
	}
	
	public String getRicetta()
	{
		return ricetta.get();
	}
	
	public String getOrdine()
	{
		return ordine.get();
	}
	
	public void setCarica(String carica)
	{
		this.carica.set(carica);
	}
	
	public void setCliente(String cliente)
	{
		this.cliente.set(cliente);
	}
	
	public void setDispo(String dispo)
	{
		this.dispo.set(dispo);
	}
	
	public void setArticolo(String articolo)
	{
		this.articolo.set(articolo);
	}
	
	public void setColore(String colore)
	{
		this.colore.set(colore);
	}
	
	public void setBagno(String bagno)
	{
		this.bagno.set(bagno);
	}
	
	public void setMetri(String metri)
	{
		this.metri.set(metri);
	}
	
	public void setRicetta(String ricetta)
	{
		this.ricetta.set(ricetta);
	}
	
	public void setOrdine(String priorita)
	{
		this.ordine.set(priorita);
	}
	
	public String getId_tint()	{		return id_tint.get();	}
	
	public SimpleStringProperty id_tintProperty()	{		return id_tint;	}
	
	public void setId_tint(String id_tint)	{		this.id_tint.set(id_tint);	}
	
	public String getUff_tint()	{		return uff_tint.get();	}
	
	public SimpleStringProperty uff_tintProperty()	{		return uff_tint;	}
	
	public void setUff_tint(String uff_tint)	{		this.uff_tint.set(uff_tint);	}
	
	public String getPesatura()	{		return pesatura.get();	}
	
	public SimpleStringProperty pesaturaProperty()	{		return pesatura;	}
	
	public void setPesatura(String pesatura)	{		this.pesatura.set(pesatura);	}
	
	public String getSciogli()	{		return sciogli.get();	}
	
	public SimpleStringProperty sciogliProperty()	{		return sciogli;	}
	
	public void setSciogli(String sciogli)	{		this.sciogli.set(sciogli);	}
	
	public String getDataUffTint() 	{ 		return dataUffTint.get(); 	}
	
	public SimpleStringProperty dataUffTintProp() 	{ 		return dataUffTint; 	}
	
	public void setDataUffTint(String dataUffTint) 	{		this.dataUffTint.set(dataUffTint);	}
	
}
