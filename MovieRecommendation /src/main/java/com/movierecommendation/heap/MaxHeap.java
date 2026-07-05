package com.movierecommendation.heap;

/**
 * A generic Max-Heap implementation using an internal array.
 * The element with the highest priority (as defined by Comparable) sits at the root.
 *
 * @param <T> type that implements Comparable
 */
public class MaxHeap<T extends Comparable<T>> {

    private Object[] heap;
    private int size;
    private static final int DEFAULT_CAPACITY = 64;

    public MaxHeap() {
        heap = new Object[DEFAULT_CAPACITY];
        size = 0;
    }

    public MaxHeap(int capacity) {
        heap = new Object[capacity + 1];
        size = 0;
    }

    // ------------------------------------------------------------------ //
    //  Core heap operations
    // ------------------------------------------------------------------ //

    /**
     * Insert a new element and restore heap property (sift-up).
     */
    public void insert(T element) {
        ensureCapacity();
        heap[size] = element;
        siftUp(size);
        size++;
    }

    /**
     * Return (but do not remove) the maximum element.
     */
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) throw new java.util.NoSuchElementException("Heap is empty");
        return (T) heap[0];
    }

    /**
     * Remove and return the maximum element; restore heap property (sift-down).
     */
    @SuppressWarnings("unchecked")
    public T extractMax() {
        if (isEmpty()) throw new java.util.NoSuchElementException("Heap is empty");
        T max = (T) heap[0];
        size--;
        heap[0] = heap[size];
        heap[size] = null;
        if (size > 0) siftDown(0);
        return max;
    }

    public int size()    { return size; }
    public boolean isEmpty() { return size == 0; }

    // ------------------------------------------------------------------ //
    //  Private helpers
    // ------------------------------------------------------------------ //

    /** Moves element at index up until heap property is restored. */
    @SuppressWarnings("unchecked")
    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            T child  = (T) heap[index];
            T par    = (T) heap[parent];
            if (child.compareTo(par) < 0) break;   // child <= parent  → done
            swap(index, parent);
            index = parent;
        }
    }

    /** Moves element at index down until heap property is restored. */
    @SuppressWarnings("unchecked")
    private void siftDown(int index) {
        while (true) {
            int left  = 2 * index + 1;
            int right = 2 * index + 2;
            int largest = index;

            if (left < size && ((T) heap[left]).compareTo((T) heap[largest]) > 0)
                largest = left;
            if (right < size && ((T) heap[right]).compareTo((T) heap[largest]) > 0)
                largest = right;

            if (largest == index) break;
            swap(index, largest);
            index = largest;
        }
    }

    private void swap(int i, int j) {
        Object tmp = heap[i];
        heap[i]    = heap[j];
        heap[j]    = tmp;
    }

    private void ensureCapacity() {
        if (size >= heap.length) {
            Object[] bigger = new Object[heap.length * 2];
            System.arraycopy(heap, 0, bigger, 0, heap.length);
            heap = bigger;
        }
    }

    /**
     * Returns a snapshot of all elements (unsorted).
     */
    @SuppressWarnings("unchecked")
    public java.util.List<T> toList() {
        java.util.List<T> list = new java.util.ArrayList<>();
        for (int i = 0; i < size; i++) list.add((T) heap[i]);
        return list;
    }
}
