
package com.crio.warmup.stock;

import com.crio.warmup.stock.dto.*;
import com.crio.warmup.stock.log.UncaughtExceptionHandler;
import com.crio.warmup.stock.portfolio.PortfolioManager;
import com.crio.warmup.stock.portfolio.PortfolioManagerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.web.client.RestTemplate;

 
 
public class PortfolioManagerApplication {
 
  public static List<String> mainReadFile(String[] args) throws IOException, URISyntaxException {
    ObjectMapper objMapper = getObjectMapper();
    File file = resolveFileFromResources(args[0]);
    List<String> ans = new ArrayList<>();
 
    PortfolioTrade[] trades = objMapper.readValue(file, PortfolioTrade[].class);
 
    for (PortfolioTrade trade: trades){
      ans.add(trade.getSymbol());
    }
     return ans;
  }
 
  private static void printJsonObject(Object object) throws IOException {
    Logger logger = Logger.getLogger(PortfolioManagerApplication.class.getCanonicalName());
    ObjectMapper mapper = new ObjectMapper();
    logger.info(mapper.writeValueAsString(object));
  }
 
  private static File resolveFileFromResources(String filename) throws URISyntaxException {
    return Paths.get(
        Thread.currentThread().getContextClassLoader().getResource(filename).toURI()).toFile();
  }
 
  private static ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }
 
  public static List<String> debugOutputs() {
    try{
      String valueOfArgument0 = "trades.json";
      String resultOfResolveFilePathArgs0 = resolveFileFromResources(valueOfArgument0).toString();
      String toStringOfObjectMapper = getObjectMapper().toString();
 
      // String[] arges = {valueOfArgument0, "2019-12-12"};
     
      // mainReadQuotes(arges);
      // mainCalculateSingleReturn(arges);
 
      // StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
 
      // StringBuilder stackFunctions = new StringBuilder();
      // StringBuilder stackLines = new StringBuilder();
 
      // for (StackTraceElement element : stackTrace) {
      //   stackFunctions.append(element.getMethodName()).append(" ");
      //   stackLines.append(element.getLineNumber()).append(" ");
      // }
 
      String functionNameFromTestFileInStackTrace = "mainReadFile";
      String lineNumberFromTestFileInStackTrace = "";
 
      return Arrays.asList(new String[]{valueOfArgument0, resultOfResolveFilePathArgs0,
          toStringOfObjectMapper, functionNameFromTestFileInStackTrace,
          lineNumberFromTestFileInStackTrace});
    }catch(URISyntaxException e){
      e.printStackTrace();
    }
   
    return null;
  }
 
  public static List<String> mainReadQuotes(String[] args) throws IOException, URISyntaxException {
    List<TotalReturnsDto> requiredData = new ArrayList<>();
    for (PortfolioTrade trade: readTradesFromJson(args[0])){
      LocalDate endDate = LocalDate.parse(args[1]);
 
      String urlString = prepareUrl(trade, endDate, getToken());
      RestTemplate restTemplate = new RestTemplate();
      TiingoCandle[] apiResponse = restTemplate.getForObject(urlString, TiingoCandle[].class);
 
      String tradeSymbol = trade.getSymbol();
      Double closinfPrice = apiResponse[apiResponse.length-1].getClose();
      requiredData.add(new TotalReturnsDto(tradeSymbol, closinfPrice));
    }
 
    Collections.sort(requiredData, new ClosingPriceComparator());
   
    List<String> ans = new ArrayList<>();
    for (TotalReturnsDto sortedTrade: requiredData){
      ans.add(sortedTrade.getSymbol());
    }
 
     return ans;
  }
 
  public static List<PortfolioTrade> readTradesFromJson(String filename) throws IOException, URISyntaxException {
    ObjectMapper objMapper = getObjectMapper();
    File file = resolveFileFromResources(filename);
 
    PortfolioTrade[] trades = objMapper.readValue(file, PortfolioTrade[].class);
    List<PortfolioTrade> trades_list = Arrays.asList(trades);
   
    return trades_list;
  }
 
 
  // TODO:
  //  Build the Url using given parameters and use this function in your code to cann the API.
  public static String prepareUrl(PortfolioTrade trade, LocalDate endDate, String token) {
    String url = String.format("https://api.tiingo.com/tiingo/daily/%s/prices?startDate=%tF&endDate=%tF&token=%s",
    trade.getSymbol(), trade.getPurchaseDate(), endDate, token);
   
    return url;
  }
 
 
  public static String getToken(){
    return "eceef3d43f1b2b8399c5c220f4f4972ffd5ca280";
  }
 
  public static Double getOpeningPriceOnStartDate(List<Candle> candles) {
    int n = candles.size();
    if (n > 0){
      return candles.get(0).getOpen();
    }
    return 0.0;
  }
 
  public static Double getClosingPriceOnEndDate(List<Candle> candles) {
    int n = candles.size();
    if (n > 0){
      return candles.get(n-1).getClose();
    }
    return 0.0;
  }
 
  public static List<Candle> fetchCandles(PortfolioTrade trade, LocalDate endDate, String token) {
    String urlString = prepareUrl(trade, endDate, getToken());
    RestTemplate restTemplate = new RestTemplate();
    List<Candle> candles = Arrays.asList(restTemplate.getForObject(urlString, TiingoCandle[].class));
 
    return candles;
  }
 
  public static List<AnnualizedReturn> mainCalculateSingleReturn(String[] args)
      throws IOException, URISyntaxException {
    List<AnnualizedReturn> annualReturns = new ArrayList<>();
    String filename = args[0];
    LocalDate endDate = LocalDate.parse(args[1]);
 
    for (PortfolioTrade trade: readTradesFromJson(filename)){
     
      List<Candle> candles = fetchCandles(trade, endDate, "eceef3d43f1b2b8399c5c220f4f4972ffd5ca280");
      Double buyPrice = getOpeningPriceOnStartDate(candles);
      Double sellPrice = getClosingPriceOnEndDate(candles);
      AnnualizedReturn annualReturn = calculateAnnualizedReturns(endDate, trade, buyPrice, sellPrice);
 
      annualReturns.add(annualReturn);
    }
 
    Collections.sort(annualReturns, (a, b)->new AnnualizedReturnComparator().compare(b, a));
    return annualReturns;
  }
 
  public static AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {
      Double HPR = CalculateHPR(buyPrice, sellPrice, 0.0);
 
      Double time = calculateHoldingPeriod(trade.getPurchaseDate(), endDate);
      Double annualizedReturn = Math.pow(1+HPR, 1/time) - 1;
 
      return new AnnualizedReturn(trade.getSymbol(), annualizedReturn, HPR);
  }
 
  public static Double CalculateHPR(Double buyPrice, Double sellPrice, Double divident){
    return (sellPrice-buyPrice+divident)/buyPrice;
  }
 
  public static double calculateHoldingPeriod(LocalDate startDate, LocalDate endDate){
    long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
    return (double) daysBetween / 365.0;
  }
 
  public static List<AnnualizedReturn> mainCalculateReturnsAfterRefactor(String[] args)
      throws Exception {
      String file = args[0];
      LocalDate endDate = LocalDate.parse(args[1]);
      // String contents = readFileAsString(file);
      // ObjectMapper objectMapper = getObjectMapper();
 
      PortfolioManager portfolioManager = PortfolioManagerFactory.getPortfolioManager(new RestTemplate());
      List<PortfolioTrade> portfolioTrades = readTradesFromJson(file);
     
      return portfolioManager.calculateAnnualizedReturn(portfolioTrades, endDate);
  }
 
 
  public static void main(String[] args) throws Exception {
    Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionHandler());
    ThreadContext.put("runId", UUID.randomUUID().toString());
 
    // printJsonObject(mainCalculateReturnsAfterRefactor(args));
  }
}




