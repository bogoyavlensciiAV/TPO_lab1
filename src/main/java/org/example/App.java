package org.example;

import org.example.fibheap.FibonacciHeap;

import java.util.List;

public class App
{
    public static void main( String[] args )
    {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(Integer.MAX_VALUE);
        heap.insert(Integer.MAX_VALUE);
        heap.removeMin();

        List<String> log = heap.getLog();
        for (String s: log){
            System.out.println(s);
        }
    }
}
