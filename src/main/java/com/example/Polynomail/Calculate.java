package com.example.Polynomail;

import java.io.File;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Calculate {
	public static void main(String[] args) {
        try {
            String filename = args.length > 0 ? args[0] : "input.json";
            
           
            List<Point> points = readPointsFromJson(filename);
            
           
            BigInteger secret = calculateSecret(points);
            
            System.out.println("Secret: " + secret);
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
	static List<Point> readPointsFromJson(String filename) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        
       
        InputStream inputStream = Calculate.class.getClassLoader().getResourceAsStream(filename);
        
        if (inputStream == null) {
            throw new Exception("File not found in resources: " + filename);
        }
        
        JsonNode root = mapper.readTree(inputStream);

        int k = root.get("keys").get("k").asInt();
        List<Point> points = new ArrayList<>();

       
        Iterator<String> fieldNames = root.fieldNames();
        while (fieldNames.hasNext()) {
            String key = fieldNames.next();
            if (!key.equals("keys")) {
                int x = Integer.parseInt(key);
                JsonNode point = root.get(key);
                int base = point.get("base").asInt();
                String value = point.get("value").asText();

                
                BigInteger y = new BigInteger(value, base);
                points.add(new Point(x, y));
            }
        }
        points.sort((p1, p2) -> Integer.compare(p1.x, p2.x));
        

        return points.subList(0, Math.min(k, points.size()));
    }

    
   
    static BigInteger calculateSecret(List<Point> points) {
        BigInteger secret = BigInteger.ZERO;
        
        for (int i = 0; i < points.size(); i++) {
            Point pi = points.get(i);
            
           
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            
            for (int j = 0; j < points.size(); j++) {
                if (i != j) {
                    Point pj = points.get(j);
                    numerator = numerator.multiply(BigInteger.valueOf(-pj.x));
                    denominator = denominator.multiply(BigInteger.valueOf(pi.x - pj.x));
                }
            }
            
           
            BigInteger term = pi.y.multiply(numerator).divide(denominator);
            secret = secret.add(term);
        }
        
        return secret;
    }
    
    
    static class Point {
        int x;
        BigInteger y;
        
        Point(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
        
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }
}
