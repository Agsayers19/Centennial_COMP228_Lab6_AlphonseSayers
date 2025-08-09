package ca.centennial.comp228.lab6.alphonsesayers;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class LottoResult {
    private Integer id;                
    private final int runNumber;
    private final List<Integer> numbers; 
    private Timestamp createdAt;       

    public LottoResult(int runNumber, List<Integer> numbers) {
        this.runNumber = runNumber;
        this.numbers = new ArrayList<>(numbers);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getRunNumber() { return runNumber; }
    public List<Integer> getNumbers() { return new ArrayList<>(numbers); }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
