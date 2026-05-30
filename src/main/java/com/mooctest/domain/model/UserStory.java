package com.mooctest.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class UserStory {
    private final String id;
    private final String title;
    private final String description;
    private final String testCodeTemplate;
    private final String testClassName;
    private final String productionClassName;
    private boolean completed;

    public UserStory(String title, String description, String testCodeTemplate,
                     String testClassName, String productionClassName) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.testCodeTemplate = testCodeTemplate;
        this.testClassName = testClassName;
        this.productionClassName = productionClassName;
        this.completed = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTestCodeTemplate() { return testCodeTemplate; }
    public String getTestClassName() { return testClassName; }
    public String getProductionClassName() { return productionClassName; }
    public boolean isCompleted() { return completed; }

    public void markCompleted() {
        this.completed = true;
    }
}
