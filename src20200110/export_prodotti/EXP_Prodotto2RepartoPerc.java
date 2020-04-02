package export_prodotti;

public class EXP_Prodotto2RepartoPerc 
{
    private String codice = "";
    private double foderaPerc = 0d;
    private double abbPerc = 0d;
    private double fsPerc = 0d;
    private double totFodera = 0d;
    private double totAbb = 0d;
    private double totFs = 0d;
    private String classeSpec = "";
    private String tipo = "";

    public String getCodice() 
    {
	return codice;
    }

    public void setCodice(String codice) 
    {
	this.codice = codice;
    }

    public double getFoderaPerc()
    {
	return foderaPerc;
    }

    public void setFoderaPerc(double foderaPerc) 
    {
	this.foderaPerc = foderaPerc;
    }

    public double getAbbPerc() 
    {
	return abbPerc;
    }

    public void setAbbPerc(double abbPerc)
    {
	this.abbPerc = abbPerc;
    }

    public double getFsPerc() 
    {
	return fsPerc;
    }

    public void setFsPerc(double fsPerc)
    {
	this.fsPerc = fsPerc;
    }  

    public double getTotFodera() {
	return totFodera;
    }

    public void setTotFodera(double totFodera) {
	this.totFodera = totFodera;
    }

    public double getTotAbb() {
	return totAbb;
    }

    public void setTotAbb(double totAbb) {
	this.totAbb = totAbb;
    }

    public double getTotFs() {
	return totFs;
    }

    public void setTotFs(double totFs) {
	this.totFs = totFs;
    }

    public String getClasseSpec() {
	return classeSpec;
    }

    public void setClasseSpec(String classeSpec) {
	this.classeSpec = classeSpec;
    }

    public String getTipo()
    {
	return tipo;
    }

    public void setTipo(String tipo)
    {
	this.tipo = tipo;
    }
    
    
}