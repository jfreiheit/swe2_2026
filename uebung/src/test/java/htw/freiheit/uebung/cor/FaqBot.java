package htw.freiheit.uebung.cor;

public class FaqBot extends SupportHandler {

    @Override
    protected boolean kannBearbeiten(int grad) {
        return grad == 0;
    }

    @Override
    protected String loeseProblem(String problem) {
        System.out.println("FaqBot hat gelöst: " + problem);
        return getClass().getSimpleName();
    }
}
