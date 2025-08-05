package com.lavanya.automation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.apache.commons.lang3.tuple.Pair;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;

public class CheckersGameAutomation {

	private Map<Pair<Integer, Integer>, WebElement> boardPositions = new LinkedHashMap<Pair<Integer, Integer>, WebElement>();
	private Map<WebElement, Pair<Integer, Integer>> webElementLocations = new LinkedHashMap<WebElement, Pair<Integer, Integer>>();

	public WebDriver systemSetUp() {
		String path = System.getProperty("user.dir");

		System.setProperty("webdriver.chrome.driver", path+"/chromedriver/chromedriver.exe");
		ChromeOptions chromeOptions = new ChromeOptions();

		chromeOptions.addArguments("--remote-allow-origins=*","ignore-certificate-errors");

		WebDriver	driver = new ChromeDriver(chromeOptions);
		//WebDriver driver = new ChromeDriver();
		return driver;
	}

	public void checkersSitePageUp(WebDriver driver) throws InterruptedException {
		driver.get("https://www.gamesforthebrain.com/game/checkers/");
		Thread.sleep(3000);
		String title = driver.getTitle();
		System.out.println(title);
		Assert.assertEquals("Checkers - Games for the Brain", title);
	}

	public void loadBoardPositions(WebDriver driver) {

		WebElement board = driver.findElement(By.id("board"));
		List<WebElement> boardLines = board.findElements(By.cssSelector("div[class*=\"line\"]"));

		for (int i = 0; i < boardLines.size(); i++) {
			List<WebElement> currentRowCells = boardLines.get(i).findElements(By.xpath("./*"));

			for (int j = 0; j < currentRowCells.size(); j++) {
				boardPositions.put(Pair.of(i + 1, j + 1), currentRowCells.get(j));
				webElementLocations.put(currentRowCells.get(j), Pair.of(i + 1, j + 1));
			}

		}

	}

	public boolean killLeft(WebDriver webDriver) {

		List<WebElement> orangeCells = webDriver.findElements(By.cssSelector("img[src*=\"you1\"]"));

		for (int i = 0; i < orangeCells.size(); i++) {

			Pair<Integer, Integer> posOfOrangeCell = webElementLocations.get(orangeCells.get(i));

			Integer left = (Integer) posOfOrangeCell.getLeft();
			Integer right = (Integer) posOfOrangeCell.getRight();
			
			if(left-2<=0 ||right+2>8) {
				continue;
			}

			WebElement killTargetWebElement = boardPositions.get(Pair.of(left - 2, right + 2));

			String isEmptySpace = null;

			try {
				isEmptySpace = killTargetWebElement.getAttribute("src");
			} catch (NoSuchElementException nse) {
				System.out.println(
						"Target cell is not empty " + String.valueOf(left - 2) + "," + String.valueOf(right + 2));
			}

			if (isEmptySpace != null && isEmptySpace.endsWith("gray.gif")) {

				String adjacentSpace = null;

				if(left-1<0 ||right+1>8) {
					continue;
				}
				WebElement adjacentWebElement = boardPositions.get(Pair.of(left - 1, right + 1));

				try {
					adjacentSpace = adjacentWebElement.getAttribute("src");
				} catch (NoSuchElementException nse) {
					System.out.println("Adjacent cell " + String.valueOf(left - 1) + "," + String.valueOf(right + 1)
							+ " is not occupied by blue coin");
				}

				if (adjacentSpace != null && adjacentSpace.endsWith("me1.gif")) {

					orangeCells.get(i).click();
					killTargetWebElement.click();
					return true;
				}

			}

		}

		return false;
	}

	public boolean killRight(WebDriver webDriver) {

		List<WebElement> orangeCells = webDriver.findElements(By.cssSelector("img[src*=\"you1\"]"));

		for (int i = 0; i < orangeCells.size(); i++) {

			Pair<Integer, Integer> posOfOrangeCell = webElementLocations.get(orangeCells.get(i));

			Integer left = (Integer) posOfOrangeCell.getLeft();
			Integer right = (Integer) posOfOrangeCell.getRight();

			
			if(left-2<0 ||right-2<=0) {
				continue;
			}
			
			WebElement killTargetWebElement = boardPositions.get(Pair.of(left - 2, right - 2));

			String isEmptySpace = null;

			try {
				isEmptySpace = killTargetWebElement.getAttribute("src");
			} catch (NoSuchElementException nse) {
				System.out.println(
						"Target cell is not empty " + String.valueOf(left - 2) + "," + String.valueOf(right - 2));
			}

			if (isEmptySpace != null && isEmptySpace.endsWith("gray.gif")) {

				String adjacentSpace = null;

				if(left-2<=0 ||right-1<=0) {
					continue;
				}
				
				WebElement adjacentWebElement = boardPositions.get(Pair.of(left - 1, right - 1));

				try {
					adjacentSpace = adjacentWebElement.getAttribute("src");
				} catch (NoSuchElementException nse) {
					System.out.println("Adjacent cell " + String.valueOf(left - 1) + "," + String.valueOf(right - 1)
							+ " is not occupied by blue coin");
				}

				if (adjacentSpace != null && adjacentSpace.endsWith("me1.gif")) {

					orangeCells.get(i).click();
					killTargetWebElement.click();
					return true;
				}

			}

		}

		return false;
	}

	public void move(WebDriver webDriver) {

		List<WebElement> orangeCells = webDriver.findElements(By.cssSelector("img[src*=\"you1\"]"));

		for (int i = 0; i < orangeCells.size(); i++) {

			Pair<Integer, Integer> posOfOrangeCell = webElementLocations.get(orangeCells.get(i));

			Integer left = (Integer) posOfOrangeCell.getLeft();
			Integer right = (Integer) posOfOrangeCell.getRight();

			orangeCells.get(i).click();

			WebElement targetWebElement = boardPositions.get(Pair.of(left - 1, right + 1));

			String isEmptySpace = null;

			try {
				isEmptySpace = targetWebElement.getAttribute("src");
			} catch (NoSuchElementException nse) {
				System.out.println(
						"Target cell is not empty " + String.valueOf(left - 1) + "," + String.valueOf(right + 1));
			}

			if (isEmptySpace != null && !isEmptySpace.endsWith("gray.gif")) {
				targetWebElement = boardPositions.get(Pair.of(left - 1, right - 1));
				try {
					isEmptySpace = targetWebElement.getAttribute("src");
				} catch (NoSuchElementException nse) {
					System.out.println(
							"Target cell is not empty " + String.valueOf(left - 1) + "," + String.valueOf(right - 1));
				}
				if (isEmptySpace != null && isEmptySpace.endsWith("gray.gif")) {
					targetWebElement.click();
					System.out.println("Orange coin moved to location " + String.valueOf(left - 1) + ","
							+ String.valueOf(right - 1));
					loadBoardPositions(webDriver);
					break;
				}
			} else {
				targetWebElement.click();
				System.out.println(
						"Orange coin moved to location " + String.valueOf(left - 1) + "," + String.valueOf(right + 1));
				loadBoardPositions(webDriver);
				break;
			}

		}
		System.out.println("Move Completed");
	}

	public void restart(WebDriver webDriver) throws InterruptedException {
		webDriver.findElement(By.xpath("//a[normalize-space()='Restart...']")).click();
		Thread.sleep(3000);

	}

	public static void main(String[] args) throws InterruptedException {
		CheckersGameAutomation checker = new CheckersGameAutomation();
		WebDriver driver = checker.systemSetUp();
		checker.checkersSitePageUp(driver);
		checker.loadBoardPositions(driver);

		boolean killStatus = false;

		for (int i = 0; i < 5; i++) {

			killStatus = checker.killLeft(driver);
			if (!killStatus) {
				killStatus = checker.killRight(driver);
				if (!killStatus) {
					checker.move(driver);
				}
			}
			Thread.sleep(2000);
		}
		checker.restart(driver);
		checker.checkersSitePageUp(driver);
		driver.quit();

	}

}