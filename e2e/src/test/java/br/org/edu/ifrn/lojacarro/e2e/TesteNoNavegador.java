package br.org.edu.ifrn.lojacarro.e2e;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class TesteNoNavegador {

    protected static final String SITE = System.getProperty("site", "http://localhost:4200");
    private static final long PAUSA = Long.getLong("pausa", 700);

    protected WebDriver navegador;
    protected WebDriverWait espera;

    @BeforeEach
    void abrirNavegador() {
        FirefoxOptions opcoes = new FirefoxOptions();
        if (Boolean.getBoolean("semTela")) {
            opcoes.addArguments("-headless");
        }
        navegador = new FirefoxDriver(opcoes);
        navegador.manage().window().setSize(new Dimension(1280, 900));
        espera = new WebDriverWait(navegador, Duration.ofSeconds(10));
    }

    @AfterEach
    void fecharNavegador() {
        pausa();
        navegador.quit();
    }

    protected void abrir(String caminho) {
        navegador.get(SITE + "/#" + caminho);
        pausa();
    }

    protected WebElement esperar(By seletor) {
        return espera.until(ExpectedConditions.visibilityOfElementLocated(seletor));
    }

    protected void clicar(By seletor) {
        espera.until(ExpectedConditions.elementToBeClickable(seletor)).click();
        pausa();
    }

    protected void digitar(By seletor, String texto) {
        WebElement campo = esperar(seletor);
        campo.clear();
        campo.sendKeys(texto);
        pausa();
    }

    protected void esperarTexto(String texto) {
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), texto));
    }

    protected void confirmarAlerta() {
        espera.until(ExpectedConditions.alertIsPresent()).accept();
        pausa();
    }

    protected void entrar(String email, String senha) {
        abrir("/login");
        digitar(By.id("email"), email);
        digitar(By.id("senha"), senha);
        clicar(By.cssSelector("button[type=submit]"));
    }

    protected void pausa() {
        try {
            Thread.sleep(PAUSA);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
