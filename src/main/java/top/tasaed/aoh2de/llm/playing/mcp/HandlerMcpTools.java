package top.tasaed.aoh2de.llm.playing.mcp;

import java.util.List;
import java.util.Map;

public final class HandlerMcpTools {
    private static final List<String> BUILDING_TYPES =
            List.of("farm", "port", "fort", "tower", "library", "armoury", "workshop", "market", "supply");

    public static final McpToolDefinition TURN_STATS = new McpToolDefinition(
            "turn_get_stats",
            "Query the current turn phase and end-turn button state.",
            object(Map.of(), List.of()),
            successWithResult(object(
                    Map.of(
                            "turnId", integer(),
                            "turnState", string("Game turn-state enum name."),
                            "buttonClickable", bool(),
                            "hasCurrentMilitaryAction", bool(),
                            "nextEventAvailable", bool(),
                            "newTurnReady", bool()),
                    List.of(
                            "turnId",
                            "turnState",
                            "buttonClickable",
                            "hasCurrentMilitaryAction",
                            "nextEventAvailable",
                            "newTurnReady"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition END_TURN = new McpToolDefinition(
            "turn_click_end_turn",
            "Click the game's End Turn button, including when handling game events. Check turn_get_stats afterward: "
                    + "resolution can take a long time and may produce events to review.",
            object(Map.of(), List.of()),
            successWithResult(object(Map.of("beforeTurnId", integer()), List.of("beforeTurnId"))),
            ToolKind.WRITE);

    public static final McpToolDefinition ARMY_LIST = new McpToolDefinition(
            "army_get_army_list",
            "List the player's non-zero armies, including armies stationed in foreign provinces.",
            object(Map.of(), List.of()),
            successWithResult(object(
                    Map.of(
                            "armyList",
                            array(object(
                                    Map.of(
                                            "provinceId", provinceId(),
                                            "troops", integerMin(1)),
                                    List.of("provinceId", "troops")))),
                    List.of("armyList"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition MOVE_ARMY = new McpToolDefinition(
            "army_move",
            "Order army movement during INPUT_ORDERS. The game validates the route, controlled troops and movement points.",
            object(
                    Map.of(
                            "fromProvinceId",
                                    provinceId("Source province; must contain an army controlled by the player."),
                            "toProvinceId", provinceId("Destination province; must differ from the source."),
                            "units",
                                    Map.of(
                                            "type", "integer",
                                            "minimum", 1,
                                            "description",
                                                    "Troop count; must not exceed the troops available for this order."),
                            "moveTo",
                                    Map.of(
                                            "type",
                                            "boolean",
                                            "default",
                                            false,
                                            "description",
                                            "Allow a multi-hop route and create an automatic marching route. "
                                                    + "When false, the destination must be adjacent.")),
                    List.of("fromProvinceId", "toProvinceId", "units")),
            successWithResult(object(
                    Map.of(
                            "civilizationId", civilizationId(),
                            "fromProvinceId", provinceId(),
                            "toProvinceId", provinceId(),
                            "units", integer(),
                            "moveTo", bool(),
                            "firstHopProvinceId", provinceId(),
                            "movementCost", integer(),
                            "remainingMovementPoints", integer(),
                            "remainingRoute", array(provinceId())),
                    List.of(
                            "civilizationId",
                            "fromProvinceId",
                            "toProvinceId",
                            "units",
                            "moveTo",
                            "firstHopProvinceId",
                            "movementCost",
                            "remainingMovementPoints",
                            "remainingRoute"))),
            ToolKind.WRITE);

    public static final McpToolDefinition CANCEL_ARMY_MOVE = new McpToolDefinition(
            "army_cancel_move",
            "Cancel an ordered army movement during INPUT_ORDERS.",
            object(
                    Map.of(
                            "fromProvinceId", provinceId("Source province of the ordered movement."),
                            "toProvinceId",
                                    provinceId(
                                            "Final destination of the ordered movement, including multi-hop routes.")),
                    List.of("fromProvinceId", "toProvinceId")),
            successWithResult(object(
                    Map.of(
                            "civilizationId", civilizationId(),
                            "fromProvinceId", provinceId(),
                            "toProvinceId", provinceId(),
                            "queuedToProvinceId", provinceId(),
                            "canceledUnits", integer(),
                            "remainingMovementPoints", integer()),
                    List.of(
                            "civilizationId",
                            "fromProvinceId",
                            "toProvinceId",
                            "queuedToProvinceId",
                            "canceledUnits",
                            "remainingMovementPoints"))),
            ToolKind.WRITE);

    public static final McpToolDefinition CONSTRUCT_BUILDING = new McpToolDefinition(
            "building_construct",
            "Construct or upgrade a building by one level in a player-owned, unoccupied land province during INPUT_ORDERS. "
                    + "Terrain, technology, building level, resources and construction availability are validated by the game.",
            object(
                    Map.of(
                            "provinceId", provinceId("Player-owned, unoccupied land province in which to build."),
                            "buildingType",
                                    enumeration(
                                            BUILDING_TYPES,
                                            "Building to construct or upgrade. Input is trimmed and converted to lowercase by the service.")),
                    List.of("provinceId", "buildingType")),
            successWithResult(object(
                    Map.of(
                            "provinceId", provinceId(),
                            "buildingType", enumeration(BUILDING_TYPES, "Constructed building type."),
                            "civilizationId", civilizationId(),
                            "currentLevel", integer(),
                            "targetLevel", integer(),
                            "constructionTurns", integer(),
                            "goldCost", integer(),
                            "movementCost", integer(),
                            "remainingGold", integer(),
                            "remainingMovementPoints", integer()),
                    List.of(
                            "provinceId",
                            "buildingType",
                            "civilizationId",
                            "currentLevel",
                            "targetLevel",
                            "constructionTurns",
                            "goldCost",
                            "movementCost",
                            "remainingGold",
                            "remainingMovementPoints"))),
            ToolKind.WRITE);

    public static final McpToolDefinition DIPLOMACY_STATS = new McpToolDefinition(
            "diplomacy_get_stats",
            "Get the player's diplomatic status with the specified civilization.",
            object(Map.of("civilizationId", civilizationId()), List.of("civilizationId")),
            successWithResult(object(
                    Map.ofEntries(
                            Map.entry("our_opinion", number()),
                            Map.entry("their_opinion", number()),
                            Map.entry("atWar", bool()),
                            Map.entry("truceTurns", integer()),
                            Map.entry("militaryAccessTurns", integer()),
                            Map.entry("nonAggressionPactTurns", integer()),
                            Map.entry("defensivePactTurns", integer()),
                            Map.entry("guaranteeTurns", integer()),
                            Map.entry(
                                    "diplomaticRelationsSuspended",
                                    bool("Whether the target civilization has closed its embassy to the player.")),
                            Map.entry(
                                    "diplomaticRelationsSuspendedTurns",
                                    integer("Remaining turns of embassy closure; 0 when no closure exists.")),
                            Map.entry(
                                    "improvingRelationsWith",
                                    bool("Whether the player is improving relations with the target civilization.")),
                            Map.entry(
                                    "improvingRelationsWithTurns",
                                    integer("Remaining turns for player's improve-relations action; -1 when none.")),
                            Map.entry(
                                    "improvingRelationsFrom",
                                    bool("Whether the target civilization is improving relations with the player.")),
                            Map.entry(
                                    "improvingRelationsFromTurns",
                                    integer("Remaining turns for target's improve-relations action; -1 when none.")),
                            Map.entry("isAllied", bool())),
                    List.of(
                            "our_opinion",
                            "their_opinion",
                            "atWar",
                            "truceTurns",
                            "militaryAccessTurns",
                            "nonAggressionPactTurns",
                            "defensivePactTurns",
                            "guaranteeTurns",
                            "diplomaticRelationsSuspended",
                            "diplomaticRelationsSuspendedTurns",
                            "improvingRelationsWith",
                            "improvingRelationsWithTurns",
                            "improvingRelationsFrom",
                            "improvingRelationsFromTurns",
                            "isAllied"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition DECLARE_WAR = new McpToolDefinition(
            "diplomacy_declare_war",
            "Declare war on the target civilization. Confirm it is not already at war and has no truce first.",
            object(Map.of("civilizationId", civilizationId()), List.of("civilizationId")),
            successWithoutResult(),
            ToolKind.WRITE);

    public static final McpToolDefinition CHANGE_RELATION = new McpToolDefinition(
            "diplomacy_change_relation",
            "Improve relations or send a diplomatic insult. An insult cancels both civilizations' improve-relations actions "
                    + "and suspends diplomatic relations. Improving relations fails with DIPLOMATIC_RELATIONS_SUSPENDED "
                    + "when the target has closed its embassy to the player. Diplomacy-point costs follow game configuration.",
            object(
                    Map.of(
                            "civilizationId", civilizationId(),
                            "type",
                                    enumeration(
                                            List.of("improve", "decrease"),
                                            "improve starts an improve-relations action; decrease sends a diplomatic insult."),
                            "turns",
                                    integer(
                                            "Valid range depends on action and game configuration: improve requires 1 through "
                                                    + "gvRelationImprove.IMPROVE_RELATIONS_MAX_NUM_OF_TURNS; decrease requires "
                                                    + "gvRelationDecrease.SUSPEND_DIPLOMATIC_RELATIONS_MIN through "
                                                    + "gvRelationDecrease.SUSPEND_DIPLOMATIC_RELATIONS_MAX.")),
                    List.of("civilizationId", "type", "turns")),
            successWithoutResult(),
            ToolKind.WRITE);

    public static final McpToolDefinition TREATY_ACTION = new McpToolDefinition(
            "diplomacy_action_treaty",
            "Send a treaty proposal from the current player to another living civilization. Success means sent, not active: "
                    + "the recipient must accept through the game's message workflow. Costs and duration limits follow game "
                    + "configuration; guarantee independence uses the actual sender's military-access ask cost. Existing "
                    + "treaties do not prevent proposals; acceptance overwrites duration rather than choosing the longer duration. "
                    + "Military access keeps per-turn maintenance costs and separate records for opposite directions.",
            object(
                    Map.of(
                            "civilizationId",
                                    integer(
                                            "Internal game civilization ID, not its display name; must be another living civilization."),
                            "type",
                                    enumeration(
                                            List.of(
                                                    "ask_military_access",
                                                    "offer_military_access",
                                                    "defensive_pact",
                                                    "non_aggression_pact",
                                                    "guarantee_independence"),
                                            "ask_military_access asks permission for the player to enter the recipient; "
                                                    + "offer_military_access offers the recipient permission to enter the player. "
                                                    + "defensive_pact and non_aggression_pact are symmetric on acceptance; only the "
                                                    + "defensive pact joins defensive wars. guarantee_independence proposes that the "
                                                    + "player guarantees the recipient, not the reverse, and joins defensive wars."),
                            "turns",
                                    Map.of(
                                            "type",
                                            "integer",
                                            "minimum",
                                            1,
                                            "description",
                                            "Maximum follows gvDipMilitaryAccess for both access operations, "
                                                    + "gvDipDefensivePact for defensive pact, gvDipNonAggression for non-aggression "
                                                    + "pact, and gvDipGuarantee for guarantee independence.")),
                    List.of("civilizationId", "type", "turns")),
            successWithoutResult(),
            ToolKind.WRITE);

    public static final McpToolDefinition SELF_SUMMARY = new McpToolDefinition(
            "self_get_summary",
            "Get the current player's civilization summary, including gold, movement points and diplomacy points.",
            object(Map.of(), List.of()),
            successWithResult(object(
                    Map.ofEntries(
                            Map.entry("gold", integer()),
                            Map.entry("movePoints", integer()),
                            Map.entry("diplomacyPoints", integer()),
                            Map.entry("technologyLevel", number()),
                            Map.entry("stability", number()),
                            Map.entry("happiness", integer()),
                            Map.entry("population", integer()),
                            Map.entry("economy", integer()),
                            Map.entry("provinceCount", integer()),
                            Map.entry("unitCount", integer()),
                            Map.entry("income", number()),
                            Map.entry("expenses", number()),
                            Map.entry("warWeariness", number()),
                            Map.entry("atWar", bool())),
                    List.of(
                            "gold",
                            "movePoints",
                            "diplomacyPoints",
                            "technologyLevel",
                            "stability",
                            "happiness",
                            "population",
                            "economy",
                            "provinceCount",
                            "unitCount",
                            "income",
                            "expenses",
                            "warWeariness",
                            "atWar"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition BUDGET_SPENDING = new McpToolDefinition(
            "self_set_budget_spending",
            "Set Taxes, Goods, Research and Investments sliders during INPUT_ORDERS. Military spending is preserved; "
                    + "Goods, Research and Investments plus military spending must fit within the game's budget limit "
                    + "(normally 100%). When the budget is non-positive, those three spending values are set to zero, matching the game UI.",
            object(
                    Map.of(
                            "goods", percentage("Goods spending percentage."),
                            "research", percentage("Research spending percentage."),
                            "investments", percentage("Investments spending percentage."),
                            "taxes", percentage("Taxation level percentage.")),
                    List.of("goods", "research", "investments", "taxes")),
            successWithResult(object(
                    Map.of(
                            "civilizationId", civilizationId(),
                            "goods", numberMin(0),
                            "research", numberMin(0),
                            "investments", numberMin(0),
                            "taxes", numberMin(0),
                            "military", integerMin(0),
                            "budget", integer()),
                    List.of("civilizationId", "goods", "research", "investments", "taxes", "military", "budget"))),
            ToolKind.WRITE);

    public static final McpToolDefinition BUDGET_SPENDING_INFO = new McpToolDefinition(
            "self_get_budget_spending_info",
            "Get current budget spending and negative-growth thresholds. Goods below min_goods reduce population growth; "
                    + "Investments below min_investments reduce economy growth; Taxes above max_taxes reduce happiness growth. "
                    + "Thresholds depend on ideology, religion and administration policy.",
            object(Map.of(), List.of()),
            successWithResult(object(
                    Map.of(
                            "budget", integer("Current civilization budget."),
                            "current",
                                    object(
                                            Map.of(
                                                    "goods", numberMin(0),
                                                    "research", numberMin(0),
                                                    "investments", numberMin(0),
                                                    "taxes", numberMin(0),
                                                    "military", integerMin(0)),
                                            List.of("goods", "research", "investments", "taxes", "military")),
                            "thresholds",
                                    object(
                                            Map.of(
                                                    "min_goods", number(),
                                                    "min_investments", number(),
                                                    "max_taxes", number()),
                                            List.of("min_goods", "min_investments", "max_taxes")),
                            "status",
                                    object(
                                            Map.of(
                                                    "goods_sufficient", bool(),
                                                    "investments_sufficient", bool(),
                                                    "taxes_acceptable", bool()),
                                            List.of("goods_sufficient", "investments_sufficient", "taxes_acceptable"))),
                    List.of("budget", "current", "thresholds", "status"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition CIVILIZATION_VIEW = new McpToolDefinition(
            "self_get_civilization_view",
            "Get the player's comprehensive CivilizationView statistics: territory, population, military, economy, "
                    + "technology, development, inflation, nuclear weapons, happiness, stability, ranking, sanctions, "
                    + "government, religion and game settings.",
            object(Map.of(), List.of()),
            successWithResult(object(
                    Map.ofEntries(
                            Map.entry(
                                    "basicInfo",
                                    object(
                                            Map.of(
                                                    "civilizationId", civilizationId(),
                                                    "name", string(),
                                                    "capitalProvinceId", provinceId(),
                                                    "capitalName", string(),
                                                    "allianceId", integer(),
                                                    "allianceName", string(),
                                                    "allianceMembers",
                                                            array(
                                                                    object(
                                                                            Map.of(
                                                                                    "civilizationId", civilizationId(),
                                                                                    "name", string()),
                                                                            List.of("civilizationId", "name")))),
                                            List.of("civilizationId", "name", "capitalProvinceId"))),
                            Map.entry(
                                    "territoryInfo",
                                    object(
                                            Map.of(
                                                    "numberOfProvinces", integer(),
                                                    "provincesByTerrain",
                                                            array(
                                                                    object(
                                                                            Map.of(
                                                                                    "terrainTypeId", integer(),
                                                                                    "terrainName", string(),
                                                                                    "provinceCount", integer()),
                                                                            List.of(
                                                                                    "terrainTypeId",
                                                                                    "terrainName",
                                                                                    "provinceCount")))),
                                            List.of("numberOfProvinces", "provincesByTerrain"))),
                            Map.entry(
                                    "populationInfo",
                                    object(Map.of("totalPopulation", integer()), List.of("totalPopulation"))),
                            Map.entry(
                                    "militaryInfo",
                                    object(
                                            Map.of(
                                                    "numberOfUnits", integer(),
                                                    "militaryUpkeep", integer(),
                                                    "upkeepPerUnit", number(),
                                                    "warWeariness", number()),
                                            List.of(
                                                    "numberOfUnits",
                                                    "militaryUpkeep",
                                                    "upkeepPerUnit",
                                                    "warWeariness"))),
                            Map.entry(
                                    "economyInfo",
                                    object(
                                            Map.of(
                                                    "totalEconomy", integer(),
                                                    "startingEconomy", integer(),
                                                    "economyDifference", integer(),
                                                    "overinvestmentPenalty", number(),
                                                    "unemploymentPopulation", integer(),
                                                    "unemploymentPercentage", number()),
                                            List.of(
                                                    "totalEconomy",
                                                    "startingEconomy",
                                                    "economyDifference",
                                                    "overinvestmentPenalty",
                                                    "unemploymentPopulation",
                                                    "unemploymentPercentage"))),
                            Map.entry(
                                    "technologyInfo",
                                    object(Map.of("technologyLevel", number()), List.of("technologyLevel"))),
                            Map.entry(
                                    "developmentInfo",
                                    object(
                                            Map.of(
                                                    "averageDevelopment", string(),
                                                    "averageDevelopmentFloat", number(),
                                                    "developmentPercentageOfTech", integer()),
                                            List.of(
                                                    "averageDevelopment",
                                                    "averageDevelopmentFloat",
                                                    "developmentPercentageOfTech"))),
                            Map.entry(
                                    "inflationInfo",
                                    object(
                                            Map.of(
                                                    "inflationCost", integer(),
                                                    "inflationPercentage", number()),
                                            List.of("inflationCost", "inflationPercentage"))),
                            Map.entry(
                                    "nukesInfo",
                                    object(
                                            Map.of(
                                                    "numberOfNukes", integer(),
                                                    "nukesLimit", integer()),
                                            List.of("numberOfNukes", "nukesLimit"))),
                            Map.entry("happinessInfo", object(Map.of("happiness", integer()), List.of("happiness"))),
                            Map.entry("stabilityInfo", object(Map.of("stability", integer()), List.of("stability"))),
                            Map.entry(
                                    "rankInfo",
                                    object(
                                            Map.of(
                                                    "rankPosition", integer(),
                                                    "rankScore", integer()),
                                            List.of("rankPosition", "rankScore"))),
                            Map.entry(
                                    "sanctionsInfo",
                                    object(Map.of("sanctionsImpact", number()), List.of("sanctionsImpact"))),
                            Map.entry(
                                    "governmentInfo",
                                    object(
                                            Map.of(
                                                    "ideologyId", integer(),
                                                    "ideologyName", string()),
                                            List.of("ideologyId", "ideologyName"))),
                            Map.entry(
                                    "religionInfo",
                                    object(
                                            Map.of(
                                                    "religionId", integer(),
                                                    "religionName", string()),
                                            List.of("religionId", "religionName"))),
                            Map.entry(
                                    "gameSettingsInfo",
                                    object(
                                            Map.of(
                                                    "difficulty", integer(),
                                                    "difficultyName", string(),
                                                    "armyRetreatThreshold", integer(),
                                                    "capitulationThreshold", integer()),
                                            List.of(
                                                    "difficulty",
                                                    "difficultyName",
                                                    "armyRetreatThreshold",
                                                    "capitulationThreshold")))),
                    List.of(
                            "basicInfo",
                            "territoryInfo",
                            "populationInfo",
                            "militaryInfo",
                            "economyInfo",
                            "technologyInfo",
                            "developmentInfo",
                            "inflationInfo",
                            "nukesInfo",
                            "happinessInfo",
                            "stabilityInfo",
                            "rankInfo",
                            "sanctionsInfo",
                            "governmentInfo",
                            "religionInfo",
                            "gameSettingsInfo"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition MESSAGE_LIST = new McpToolDefinition(
            "message_get_message_list",
            "List messages waiting in the player's diplomatic message box. Use messageId with message_action_message.",
            object(Map.of(), List.of()),
            successWithResult(object(
                    Map.of(
                            "messages",
                            array(object(
                                    Map.of(
                                            "messageId", integerMin(0),
                                            "fromCivId", civilizationId(),
                                            "messageType", string("Game MessageType enum name."),
                                            "numOfTurnsLeft", integer(),
                                            "iValue", integer(),
                                            "iValue2", integer(),
                                            "TAG", nullableString("Message-type-specific tag."),
                                            "requestsResponse", bool(),
                                            "willPauseTheGame", bool()),
                                    List.of(
                                            "messageId",
                                            "fromCivId",
                                            "messageType",
                                            "numOfTurnsLeft",
                                            "iValue",
                                            "iValue2",
                                            "TAG",
                                            "requestsResponse",
                                            "willPauseTheGame")))),
                    List.of("messages"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition MESSAGE_ACTION = new McpToolDefinition(
            "message_action_message",
            "Accept or decline a message and remove it from the player's message box. IDs are current list indexes "
                    + "and may change whenever a message is removed; query message_get_message_list again before later actions.",
            object(
                    Map.of(
                            "messageId",
                                    Map.of(
                                            "type", "integer",
                                            "minimum", 0,
                                            "description",
                                                    "Current zero-based index returned by message_get_message_list."),
                            "type",
                                    enumeration(
                                            List.of("accept", "decline"), "Whether to accept or decline the message.")),
                    List.of("messageId", "type")),
            successWithoutResult(),
            ToolKind.WRITE);

    public static final McpToolDefinition NATION_INFORMATION = new McpToolDefinition(
            "nation_get_nation_information",
            "Get a civilization's basic information; omit civilizationId to use the current player's civilization.",
            optionalCivilization(),
            successWithResult(object(
                    Map.ofEntries(
                            Map.entry("civilizationId", civilizationId()),
                            Map.entry("name", string()),
                            Map.entry("tagId", string()),
                            Map.entry("capitalProvinceId", provinceId()),
                            Map.entry("ideologyId", integer()),
                            Map.entry("religionId", integer()),
                            Map.entry("groupId", integer()),
                            Map.entry("puppetOfCivilizationId", civilizationId()),
                            Map.entry("allianceId", integer()),
                            Map.entry("holyRomanEmpireMember", bool()),
                            Map.entry("rankPosition", integer()),
                            Map.entry("rankScore", integer())),
                    List.of(
                            "civilizationId",
                            "name",
                            "tagId",
                            "capitalProvinceId",
                            "ideologyId",
                            "religionId",
                            "groupId",
                            "puppetOfCivilizationId",
                            "allianceId",
                            "holyRomanEmpireMember",
                            "rankPosition",
                            "rankScore"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition PROVINCE_LIST = new McpToolDefinition(
            "nation_get_province_list",
            "List provinces owned by a civilization; omit civilizationId to use the current player's civilization.",
            optionalCivilization(),
            successWithResult(object(
                    Map.of(
                            "provinces",
                            array(object(
                                    Map.of(
                                            "id", provinceId(),
                                            "name", string()),
                                    List.of("id", "name")))),
                    List.of("provinces"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition NEIGHBOR_CIVS = new McpToolDefinition(
            "nation_get_neighbor_civs",
            "List neighboring civilizations of a civilization; omit civilizationId to use the current player's civilization.",
            optionalCivilization(),
            successWithResult(object(
                    Map.of(
                            "neighbors",
                                    array(object(
                                            Map.of(
                                                    "id", civilizationId(),
                                                    "name", string(),
                                                    "provinceCount", integerMin(1)),
                                            List.of("id", "name", "provinceCount"))),
                            "neighborCount", integerMin(0)),
                    List.of("neighbors", "neighborCount"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition PROVINCE_INFORMATION = new McpToolDefinition(
            "province_get_information",
            "Get information about the specified province.",
            object(Map.of("provinceId", provinceId("Province whose information is requested.")), List.of("provinceId")),
            successWithResult(object(
                    Map.of(
                            "id", provinceId(),
                            "name", string(),
                            "terrainTypeId", integer(),
                            "isCoastal", bool(),
                            "population", integer(),
                            "economy", integer(),
                            "developmentLevel", number(),
                            "civilizationId", civilizationId(),
                            "buildings",
                                    object(
                                            Map.of(
                                                    "port", integerMin(0),
                                                    "farm", integerMin(0),
                                                    "workshop", integerMin(0),
                                                    "market", integerMin(0),
                                                    "library", integerMin(0),
                                                    "armoury", integerMin(0),
                                                    "supply", integerMin(0),
                                                    "fort", integerMin(0),
                                                    "tower", integerMin(0)),
                                            List.of(
                                                    "port",
                                                    "farm",
                                                    "workshop",
                                                    "market",
                                                    "library",
                                                    "armoury",
                                                    "supply",
                                                    "fort",
                                                    "tower"))),
                    List.of(
                            "id",
                            "name",
                            "terrainTypeId",
                            "isCoastal",
                            "population",
                            "economy",
                            "developmentLevel",
                            "civilizationId",
                            "buildings"))),
            ToolKind.READ_ONLY);

    public static final McpToolDefinition CURRENT_EVENT = new McpToolDefinition(
            "event_get_current_event",
            "Get armies participating in the current military event, their combined attacking troops and the defending "
                    + "civilization. Returns NO_EVENT when no event is active.",
            object(Map.of(), List.of()),
            successWithResult(object(
                    Map.of(
                            "armies",
                                    array(object(
                                            Map.of(
                                                    "attackerCivId", civilizationId(),
                                                    "fromProvinceId", provinceId(),
                                                    "toProvinceId", provinceId(),
                                                    "troops", integerMin(0),
                                                    "isPlayer", bool()),
                                            List.of(
                                                    "attackerCivId",
                                                    "fromProvinceId",
                                                    "toProvinceId",
                                                    "troops",
                                                    "isPlayer"))),
                            "totalAttackingTroops", integerMin(0),
                            "defenderCivId", civilizationId()),
                    List.of("armies", "totalAttackingTroops", "defenderCivId"))),
            ToolKind.READ_ONLY);

    private HandlerMcpTools() {}

    private static Map<String, Object> object(Map<String, Object> properties, List<String> required) {
        return Map.of("type", "object", "properties", properties, "required", required, "additionalProperties", false);
    }

    private static Map<String, Object> array(Map<String, Object> items) {
        return Map.of("type", "array", "items", items);
    }

    private static Map<String, Object> successWithoutResult() {
        return object(Map.of("success", Map.of("type", "boolean", "const", true)), List.of("success"));
    }

    private static Map<String, Object> successWithResult(Map<String, Object> resultSchema) {
        return object(
                Map.of("success", Map.of("type", "boolean", "const", true), "result", resultSchema),
                List.of("success", "result"));
    }

    private static Map<String, Object> bool() {
        return Map.of("type", "boolean");
    }

    private static Map<String, Object> bool(String description) {
        return Map.of("type", "boolean", "description", description);
    }

    private static Map<String, Object> string() {
        return Map.of("type", "string");
    }

    private static Map<String, Object> string(String description) {
        return Map.of("type", "string", "description", description);
    }

    private static Map<String, Object> nullableString(String description) {
        return Map.of("type", List.of("string", "null"), "description", description);
    }

    private static Map<String, Object> integer() {
        return Map.of("type", "integer");
    }

    private static Map<String, Object> integer(String description) {
        return Map.of("type", "integer", "description", description);
    }

    private static Map<String, Object> integerMin(int minimum) {
        return Map.of("type", "integer", "minimum", minimum);
    }

    private static Map<String, Object> number() {
        return Map.of("type", "number");
    }

    private static Map<String, Object> numberMin(int minimum) {
        return Map.of("type", "number", "minimum", minimum);
    }

    private static Map<String, Object> civilizationId() {
        return integer("Internal game civilization ID, not its display name.");
    }

    private static Map<String, Object> provinceId() {
        return integer("Internal game province ID, not its display name.");
    }

    private static Map<String, Object> provinceId(String description) {
        return integer(
                "Internal game province ID, not its display name; must be within the current game's province range. "
                        + description);
    }

    private static Map<String, Object> optionalCivilization() {
        return object(
                Map.of(
                        "civilizationId",
                        integer("Internal game civilization ID, not its display name. "
                                + "When omitted, the current player's civilization is used.")),
                List.of());
    }

    private static Map<String, Object> enumeration(List<String> values, String description) {
        return Map.of("type", "string", "enum", values, "description", description);
    }

    private static Map<String, Object> percentage(String description) {
        return Map.of("type", "number", "minimum", 0, "maximum", 100, "description", description);
    }
}
