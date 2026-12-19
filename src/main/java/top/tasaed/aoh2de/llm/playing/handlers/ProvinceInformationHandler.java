package top.tasaed.aoh2de.llm.playing.handlers;

import age.of.civilizations2.jakowski.lukasz.CFG;
import age.of.civilizations2.jakowski.lukasz.Province;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;
import top.tasaed.aoh2de.llm.playing.mcp.HandlerMcpTools;
import top.tasaed.aoh2de.llm.playing.mcp.McpToolDefinition;
import top.tasaed.aoh2de.llm.playing.mcp.McpToolProvider;
import top.tasaed.aoh2de.llm.playing.modes.HttpResponses;

public final class ProvinceInformationHandler extends GameRequestHandler implements McpToolProvider {
    @Override
    public McpToolDefinition mcpToolDefinition() {
        return HandlerMcpTools.PROVINCE_INFORMATION;
    }

    public ProvinceInformationHandler() {
        super("GET_PROVINCE_INFORMATION_FAILED", "Failed to get the province information.");
    }

    @Override
    protected ObjectNode handleOnGameThread(ObjectNode request) {
        Integer provinceId;

        try {
            provinceId =
                    request.hasNonNull("provinceId") ? request.get("provinceId").asInt() : null;
        } catch (RuntimeException exception) {
            return HttpResponses.error("INVALID_PARAMETER", "provinceId must be an integer.");
        }

        if (provinceId == null) {
            return HttpResponses.error("MISSING_PARAMETER", "provinceId is required.");
        }

        if (provinceId < 0 || provinceId >= CFG.core.getProvinSize()) {
            return HttpResponses.error("INVALID_PROVINCE_ID", "Province ID is out of range.");
        }

        Province province = CFG.core.getProv(provinceId);
        ObjectNode information = JsonNodeFactory.instance.objectNode();

        information.put("id", province.getProvID());
        information.put("name", province.getName());
        information.put("terrainTypeId", province.getTerrainTypeID());
        information.put("isCoastal", province.getNeighSeaProvincesSize() > 0);

        information.put("population", province.getPop().getPops());
        information.put("economy", province.getEco());
        information.put("developmentLevel", province.getDeveLvl());

        information.put("civilizationId", province.getCivId());

        ObjectNode buildings = JsonNodeFactory.instance.objectNode();
        buildings.put("port", province.getLvlOfPort());
        buildings.put("farm", province.getLvlOfFarm());
        buildings.put("workshop", province.getLvlOfWorkshop());
        buildings.put("market", province.getLvlOfMarket());
        buildings.put("library", province.getLvlOfLibrary());
        buildings.put("armoury", province.getLvlOfArmoury());
        buildings.put("supply", province.getLvlOfSupply());
        buildings.put("fort", province.getLvlOfFort());
        buildings.put("tower", province.getLvlOfWatchTower());

        information.set("buildings", buildings);

        return HttpResponses.success(information);
    }
}
