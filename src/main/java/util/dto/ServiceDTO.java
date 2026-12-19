package util.dto;

import Service.FriendRequestServices.PageFriendRequestService;
import Service.FriendshipServices.PageFriendshipService;
import Service.MessageServices.PageMessageService;
import Service.ReportServices.ReportService;
import Service.UserServices.PageUserService;

public record ServiceDTO(PageUserService userService, PageFriendshipService friendshipService, PageFriendRequestService friendRequestService, ReportService reportService, PageMessageService pageMessageService) {
}
