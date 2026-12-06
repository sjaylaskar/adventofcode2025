package com.japps.adventofcode.util;

public class SolutionException extends RuntimeException {

   public SolutionException(String message) {
     super(message);
   }

   public static void whip(String message) throws SolutionException {
     throw wipe(message);
   }

   public static SolutionException wipe(String message) {
     return new SolutionException(message);
   }

}
