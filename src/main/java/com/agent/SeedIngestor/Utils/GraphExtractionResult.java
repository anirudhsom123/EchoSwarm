package com.agent.SeedIngestor.Utils;

import java.util.List;

public record GraphExtractionResult(
        List<ExtractedEntity> entities,
        List<ExtractedRelation> relations
) {
    public record ExtractedEntity(String name, String type, String description) {}
    public record ExtractedRelation(String sourceName, String targetName, String relationshipType) {}
}

//import java.util.List;
//
//public class GraphExtractionResult {
//
//    private List<ExtractedEntity> entities;
//    private List<ExtractedRelation> relations;
//
//    // No-argument constructor (often required by frameworks like Spring/Jackson)
//    public GraphExtractionResult() {
//    }
//
//    // All-argument constructor
//    public GraphExtractionResult(List<ExtractedEntity> entities, List<ExtractedRelation> relations) {
//        this.entities = entities;
//        this.relations = relations;
//    }
//
//    // Getters and Setters
//    public List<ExtractedEntity> getEntities() {
//        return entities;
//    }
//
//    public void setEntities(List<ExtractedEntity> entities) {
//        this.entities = entities;
//    }
//
//    public List<ExtractedRelation> getRelations() {
//        return relations;
//    }
//
//    public void setRelations(List<ExtractedRelation> relations) {
//        this.relations = relations;
//    }
//
//    // --- Inner Class for Entity ---
//    public static class ExtractedEntity {
//        private String name;
//        private String type;
//        private String description;
//
//        public ExtractedEntity() {}
//
//        public ExtractedEntity(String name, String type, String description) {
//            this.name = name;
//            this.type = type;
//            this.description = description;
//        }
//
//        public String getName() { return name; }
//        public void setName(String name) { this.name = name; }
//
//        public String getType() { return type; }
//        public void setType(String type) { this.type = type; }
//
//        public String getDescription() { return description; }
//        public void setDescription(String description) { this.description = description; }
//    }
//
//    // --- Inner Class for Relation ---
//    public static class ExtractedRelation {
//        private String sourceName;
//        private String targetName;
//        private String relationshipType;
//
//        public ExtractedRelation() {}
//
//        public ExtractedRelation(String sourceName, String targetName, String relationshipType) {
//            this.sourceName = sourceName;
//            this.targetName = targetName;
//            this.relationshipType = relationshipType;
//        }
//
//        public String getSourceName() { return sourceName; }
//        public void setSourceName(String sourceName) { this.sourceName = sourceName; }
//
//        public String getTargetName() { return targetName; }
//        public void setTargetName(String targetName) { this.targetName = targetName; }
//
//        public String getRelationshipType() { return relationshipType; }
//        public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
//    }
//}
