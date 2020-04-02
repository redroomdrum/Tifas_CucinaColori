package export_prodotti;

public class EXP_ProdottoInfo
{
    private String codice = "";
    private String nome = "";
    private String fornitore = "";
    private String tipo = "";
    private String classe = "";
    private double qtaUsata = 0d;
    private double totArrivi = 0d;
    private double totAperti = 0d;
    private double totSaldo = -1d;
    private String statoFisico = "";

    public String getStatoFisico()
    {
	return statoFisico;
    }

    public void setStatoFisico(String statoFisico)
    {
	this.statoFisico = statoFisico;
    }

    public String getCodice()
    {
	return codice;
    }

    public void setCodice(String codice)
    {
	this.codice = codice;
    }

    public String getNome()
    {
	return nome;
    }

    public void setNome(String nome)
    {
	this.nome = nome;
    }

    public String getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore = fornitore;
    }

    public String getTipo()
    {
	return tipo;
    }

    public void setTipo(String tipo)
    {
	this.tipo = tipo;
    }

    public String getClasse()
    {
	return classe;
    }

    public void setClasse(String classe)
    {
	this.classe = classe;
    }

    public double getQtaUsata()
    {
	return qtaUsata;
    }

    public void setQtaUsata(double qtaUsata)
    {
	this.qtaUsata = qtaUsata;
    }

    public double getTotArrivi()
    {
	return totArrivi;
    }

    public void setTotArrivi(double totArrivi)
    {
	this.totArrivi = totArrivi;
    }

    public double getTotAperti()
    {
	return totAperti;
    }

    public void setTotAperti(double totAperti)
    {
	this.totAperti = totAperti;
    }

    public double getTotSaldo()
    {
	return totSaldo;
    }

    public void setTotSaldo(double totSaldo)
    {
	this.totSaldo = totSaldo;
    }
}