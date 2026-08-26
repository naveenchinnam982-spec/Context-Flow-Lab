package com.example.data

import com.example.model.ExampleFlow
import com.example.model.ExampleTurn

object ExampleFlowsData {

    val allFlows: List<ExampleFlow> = listOf(
        ExampleFlow(
            id = "product_comparison",
            title = "Product Comparison",
            subtitle = "Entity tracking & comparative resolution",
            category = "Comparative Reasoning",
            iconName = "headphones",
            description = "Demonstrates multi-entity tracking (Sony WH-1000XM5 vs Bose QuietComfort Ultra), pronoun disambiguation ('which is lighter?'), and elliptical follow-ups ('and the battery life?').",
            keyCapability = "Pronoun & comparative reference resolution",
            turns = listOf(
                ExampleTurn(
                    userMessage = "I'm comparing the Sony WH-1000XM5 and Bose QuietComfort Ultra headphones.",
                    expectedIntent = "ask_fact",
                    expectedResolvedQuery = "Provide a high-level comparison overview between Sony WH-1000XM5 and Bose QuietComfort Ultra headphones."
                ),
                ExampleTurn(
                    userMessage = "Which one is lighter?",
                    expectedIntent = "compare",
                    expectedResolvedQuery = "Which headphone is lighter: Sony WH-1000XM5 (250g) vs Bose QuietComfort Ultra (252g)?"
                ),
                ExampleTurn(
                    userMessage = "How about the battery life on both with ANC on?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "What is the active noise cancelling (ANC) battery life comparison for Sony WH-1000XM5 vs Bose QuietComfort Ultra?"
                ),
                ExampleTurn(
                    userMessage = "Does the first one fold completely flat for travel?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "Does the Sony WH-1000XM5 fold completely flat for travel compared to Bose QC Ultra?"
                ),
                ExampleTurn(
                    userMessage = "What is their return policy if I buy on Amazon?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "What is the Amazon return policy for Sony WH-1000XM5 and Bose QuietComfort Ultra headphones?"
                )
            )
        ),
        ExampleFlow(
            id = "trip_planning",
            title = "Trip Planning",
            subtitle = "Multi-attribute continuation",
            category = "Context Continuation",
            iconName = "flight",
            description = "Demonstrates sustained context across location, timing, lodging, and logistics without repeating the destination (Kyoto, November 5-day itinerary).",
            keyCapability = "Attribute accumulation & spatial reference",
            turns = listOf(
                ExampleTurn(
                    userMessage = "I'm planning a 5-day autumn trip to Kyoto in mid-November for 2 adults.",
                    expectedIntent = "ask_fact",
                    expectedResolvedQuery = "Create a 5-day autumn trip itinerary for Kyoto in mid-November for 2 adults highlighting fall foliage."
                ),
                ExampleTurn(
                    userMessage = "Where is the best neighborhood to stay for easy transit?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "What is the best neighborhood in Kyoto to stay for easy transit during a 5-day November trip for 2 adults?"
                ),
                ExampleTurn(
                    userMessage = "What about traditional ryokans with private onsens there?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "Recommend traditional ryokans with private onsen baths in or near recommended Kyoto transit neighborhoods."
                ),
                ExampleTurn(
                    userMessage = "How do we take a day trip to Nara from there?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "How to travel from Kyoto (recommended neighborhood) to Nara for a day trip, including transit lines and duration?"
                ),
                ExampleTurn(
                    userMessage = "What should we pack for the weather then?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "What clothing and essentials should be packed for mid-November autumn weather in Kyoto?"
                )
            )
        ),
        ExampleFlow(
            id = "tech_troubleshooting",
            title = "Technical Troubleshooting",
            subtitle = "Negative constraints & clarifications",
            category = "Negative Constraints",
            iconName = "build",
            description = "Demonstrates handling user feedback ('I already tried restarting'), negative constraints tracking, and asking precise clarifications when ambiguous.",
            keyCapability = "Constraint tracking & targeted clarification",
            turns = listOf(
                ExampleTurn(
                    userMessage = "My Sony Bluetooth headphones won't connect to my MacBook Pro.",
                    expectedIntent = "ask_fact",
                    expectedResolvedQuery = "How to troubleshoot Sony Bluetooth headphones failing to connect to a MacBook Pro?"
                ),
                ExampleTurn(
                    userMessage = "I already tried turning Bluetooth off and on, and restarted the Mac.",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "Troubleshoot Sony headphones not connecting to MacBook Pro, excluding Bluetooth toggling and Mac restarts."
                ),
                ExampleTurn(
                    userMessage = "The LED light blinks blue twice every few seconds.",
                    expectedIntent = "clarify",
                    expectedResolvedQuery = "What does a blue LED blinking twice on Sony headphones indicate during MacBook pairing failure?"
                ),
                ExampleTurn(
                    userMessage = "How do I force it into pairing mode?",
                    expectedIntent = "follow_up",
                    expectedResolvedQuery = "How to force Sony Bluetooth headphones into initial pairing mode (holding power button 7 seconds)?"
                )
            )
        )
    )
}
