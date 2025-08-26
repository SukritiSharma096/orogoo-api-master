package com.tuespotsolutions.service;

import com.tuespotsolutions.entity.PhonePePaymentResponseEntity;
import com.tuespotsolutions.models.PaymentStatusModel;
import com.tuespotsolutions.models.PaymentStatusResponseWithPagination;
import com.tuespotsolutions.models.PhonePeRequest;
import com.tuespotsolutions.models.PhonePeResponse;
import com.tuespotsolutions.models.phonepe.PhonePeResponseModel;
import org.apache.catalina.LifecycleState;

import java.util.List;

public interface PhonePeService {

    public PhonePeResponse callProcessApi(PhonePeRequest myRequest);

    public String getResponseFromPhonePe (PhonePeResponseModel model);

    public PaymentStatusResponseWithPagination getAllPaymentDetails(int page, int size);
}
