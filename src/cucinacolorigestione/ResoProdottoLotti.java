package cucinacolorigestione;

/**
 *
 * @author t.bernasconi
 */
public class ResoProdottoLotti 
{
    private String lotto = "";
    private int numeroLotti = -1;
    private int pesoLotto = -1;

    public String getLotto()
    {
	return lotto;
    }

    public void setLotto(String lotto)
    {
	this.lotto = lotto;
    }

    public int getNumeroLotti()
    {
	return numeroLotti;
    }

    public void setNumeroLotti(int numeroLotti)
    {
	this.numeroLotti = numeroLotti;
    }

    public int getPesoLotto()
    {
	return pesoLotto;
    }

    public void setPesoLotto(int pesoLotto)
    {
	this.pesoLotto = pesoLotto;
    }
}