package com.qcells.cciconnectorservice.dispatch.controller;

import com.qcells.cciconnectorservice.dispatch.dto.DispatchReqDto;
import com.qcells.cciconnectorservice.dispatch.service.DispatchService;
import com.qcells.cciconnectorservice.utils.logger.AppLogger;
import com.qcells.cciconnectorservice.utils.response.QResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@Getter
@Setter
@RestController
@RequestMapping("/dispatch")
public class DispatchController {
    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping("/request")
    public ResponseEntity<Object> requestDispatch(HttpServletRequest request,
                                                  @Valid @RequestBody DispatchReqDto dispatchReqDto) {
        var methodName = "requestDispatch";
        log.info(AppLogger.quickLog(methodName, "Dispatch request message : %s".formatted(dispatchReqDto)));


        var dispatchResDto = dispatchService.sendDispatch(dispatchReqDto);
        var qResponse = new QResponse(request.getRequestURI(), HttpStatus.OK, "", dispatchResDto);
        return new ResponseEntity<>(qResponse, qResponse.getStatus());


    }


}
