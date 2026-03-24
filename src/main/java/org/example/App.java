package org.example;

import org.example.fibheap.FibonacciHeap;

import java.util.List;

public class App
{
    public static void main( String[] args )
    {
        FibonacciHeap heap = new FibonacciHeap();
        heap.insert(1);
        heap.insert(2);
        heap.insert(3);
        heap.insert(4);
        heap.removeMin();

        List<String> log = heap.getLog();
        for (String s: log){
            System.out.println(s);
        }
    }
}
